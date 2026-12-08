package com.iiitb.erp.controller;

import com.iiitb.erp.dto.StudentSpecialisationDetailDto;
import com.iiitb.erp.service.SpecialisationService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.core.oidc.user.OidcUser;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/** Endpoints for normal users = students (ROLE_USER). A student only ever sees their own data. */
@RestController
@RequestMapping("/api/student")
@RequiredArgsConstructor
public class StudentSpecialisationController {

    private final SpecialisationService specialisationService;

    @GetMapping("/specialisation")
    public StudentSpecialisationDetailDto mySpecialisation(@AuthenticationPrincipal OidcUser user) {
        return specialisationService.getStudentDetailByEmail(user.getEmail());
    }
}
