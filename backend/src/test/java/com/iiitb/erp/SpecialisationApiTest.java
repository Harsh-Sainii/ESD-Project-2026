package com.iiitb.erp;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfEnvironmentVariable;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.hasSize;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.oidcLogin;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.springframework.security.core.authority.SimpleGrantedAuthority;

/**
 * Integration tests against the real MySQL database loaded with database/*.sql.
 * They only run when the environment variable ERP_IT=true is set:
 *   ERP_IT=true mvn test
 */
@SpringBootTest
@AutoConfigureMockMvc
@EnabledIfEnvironmentVariable(named = "ERP_IT", matches = "true")
class SpecialisationApiTest {

    @Autowired
    private MockMvc mvc;

    private static org.springframework.test.web.servlet.request.RequestPostProcessor admin() {
        return oidcLogin().idToken(t -> t.claim("email", "admin.erp.demo@gmail.com"))
                .authorities(new SimpleGrantedAuthority("ROLE_ADMIN"));
    }

    private static org.springframework.test.web.servlet.request.RequestPostProcessor student() {
        return oidcLogin().idToken(t -> t.claim("email", "aarav.sharma@example.com"))
                .authorities(new SimpleGrantedAuthority("ROLE_USER"));
    }

    @Test
    void notLoggedIn_returns401Json() throws Exception {
        mvc.perform(get("/api/admin/students/specialisations"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.message").exists());
    }

    @Test
    void student_cannotCallAdminApi() throws Exception {
        mvc.perform(get("/api/admin/students/specialisations").with(student()))
                .andExpect(status().isForbidden());
    }

    @Test
    void admin_reportAll() throws Exception {
        mvc.perform(get("/api/admin/students/specialisations").with(admin()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalStudents").value(12))
                .andExpect(jsonPath("$.specialisedStudents").value(6))
                .andExpect(jsonPath("$.countBySpecialisation['Theory & Systems']").value(2))
                .andExpect(jsonPath("$.countBySpecialisation['Data Science']").value(2));
    }

    @Test
    void exactly20Credits_isNotSpecialised() throws Exception {
        mvc.perform(get("/api/admin/students/specialisations").param("search", "MT2026005").with(admin()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.students", hasSize(1)))
                .andExpect(jsonPath("$.students[0].earnedSpecialisations", hasSize(0)))
                .andExpect(jsonPath("$.students[0].credits[0].credits").value(20));
    }

    @Test
    void filterByDomainAndSpecialisation() throws Exception {
        mvc.perform(get("/api/admin/students/specialisations")
                        .param("domainId", "2").param("specialisationId", "4").with(admin()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.students", hasSize(1)))
                .andExpect(jsonPath("$.students[0].rollNumber").value("MT2026007"));
    }

    @Test
    void notSpecialisedFilter() throws Exception {
        mvc.perform(get("/api/admin/students/specialisations").param("status", "NOT_SPECIALISED").with(admin()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.students", hasSize(6)));
    }

    @Test
    void unknownDomain_returns404() throws Exception {
        mvc.perform(get("/api/admin/students/specialisations").param("domainId", "999").with(admin()))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message", containsString("Domain")));
    }

    @Test
    void badParams_return400() throws Exception {
        mvc.perform(get("/api/admin/students/specialisations").param("domainId", "abc").with(admin()))
                .andExpect(status().isBadRequest());
        mvc.perform(get("/api/admin/students/specialisations").param("domainId", "-1").with(admin()))
                .andExpect(status().isBadRequest());
        mvc.perform(get("/api/admin/students/specialisations").param("status", "WRONG").with(admin()))
                .andExpect(status().isBadRequest());
        mvc.perform(get("/api/admin/students/specialisations").param("search", "x'; drop").with(admin()))
                .andExpect(status().isBadRequest());
        mvc.perform(get("/api/admin/students/specialisations")
                        .param("specialisationId", "1").param("status", "NOT_SPECIALISED").with(admin()))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message", containsString("Conflicting")));
        mvc.perform(get("/api/admin/students/abc/specialisation").with(admin()))
                .andExpect(status().isBadRequest());
    }

    @Test
    void studentDetail_and404() throws Exception {
        mvc.perform(get("/api/admin/students/1/specialisation").with(admin()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.summary.primarySpecialisation").value("Theory & Systems"))
                .andExpect(jsonPath("$.courses", hasSize(6)));
        mvc.perform(get("/api/admin/students/9999/specialisation").with(admin()))
                .andExpect(status().isNotFound());
    }

    @Test
    void student_seesOwnSpecialisation() throws Exception {
        mvc.perform(get("/api/student/specialisation").with(student()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.summary.rollNumber").value("MT2026001"))
                .andExpect(jsonPath("$.summary.primarySpecialisation").value("Theory & Systems"));
    }

    @Test
    @Transactional
    void compute_requiresCsrf_thenWorks() throws Exception {
        mvc.perform(post("/api/admin/students/specialisations/compute").with(admin()))
                .andExpect(status().isForbidden());
        mvc.perform(post("/api/admin/students/specialisations/compute").with(admin()).with(csrf()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.studentsProcessed").value(12))
                .andExpect(jsonPath("$.specialisationAssigned").value(6));
    }

    @Test
    void me_returnsRole() throws Exception {
        mvc.perform(get("/api/me").with(admin()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.role").value("ADMIN"));
    }
}
