package com.iiitb.erp.config;

import com.iiitb.erp.security.ErpOidcUserService;
import com.iiitb.erp.security.JsonSecurityErrorHandler;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpStatus;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.oauth2.core.OAuth2AuthenticationException;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.www.BasicAuthenticationFilter;
import org.springframework.security.web.csrf.CookieCsrfTokenRepository;
import org.springframework.security.web.csrf.CsrfTokenRequestAttributeHandler;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;

@Configuration
@EnableWebSecurity
public class SecurityConfig {

    private final ErpOidcUserService oidcUserService;
    private final JsonSecurityErrorHandler securityErrorHandler;
    private final String frontendUrl;

    public SecurityConfig(ErpOidcUserService oidcUserService,
                          JsonSecurityErrorHandler securityErrorHandler,
                          @Value("${app.frontend-url}") String frontendUrl) {
        this.oidcUserService = oidcUserService;
        this.securityErrorHandler = securityErrorHandler;
        this.frontendUrl = frontendUrl;
    }

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
            // ---------- RBAC: who can call what ----------
            .authorizeHttpRequests(auth -> auth
                .requestMatchers("/oauth2/**", "/login/**", "/error").permitAll()
                .requestMatchers("/api/admin/**").hasRole("ADMIN")
                .requestMatchers("/api/student/**").hasRole("USER")
                .requestMatchers("/api/**").authenticated()
                .anyRequest().denyAll())

            // ---------- Google OAuth2 / OpenID Connect login ----------
            .oauth2Login(oauth -> oauth
                .userInfoEndpoint(userInfo -> userInfo.oidcUserService(oidcUserService))
                .successHandler((request, response, authentication) ->
                        response.sendRedirect(frontendUrl + "/"))
                .failureHandler((request, response, exception) -> {
                    String message = "Login failed";
                    if (exception instanceof OAuth2AuthenticationException oae
                            && oae.getError().getDescription() != null) {
                        message = oae.getError().getDescription();
                    }
                    response.sendRedirect(frontendUrl + "/login?error="
                            + URLEncoder.encode(message, StandardCharsets.UTF_8));
                }))

            // ---------- Logout (POST /api/logout) ----------
            .logout(logout -> logout
                .logoutUrl("/api/logout")
                .invalidateHttpSession(true)
                .deleteCookies("JSESSIONID")
                .logoutSuccessHandler((request, response, authentication) ->
                        response.setStatus(HttpStatus.OK.value())))

            // ---------- JSON 401 / 403 instead of redirects ----------
            .exceptionHandling(ex -> ex
                .authenticationEntryPoint(securityErrorHandler)
                .accessDeniedHandler(securityErrorHandler))

            // ---------- CSRF protection for the cookie-based session ----------
            .csrf(csrf -> csrf
                .csrfTokenRepository(CookieCsrfTokenRepository.withHttpOnlyFalse())
                .csrfTokenRequestHandler(new CsrfTokenRequestAttributeHandler()))
            .addFilterAfter(new CsrfCookieFilter(), BasicAuthenticationFilter.class);

        return http.build();
    }
}
