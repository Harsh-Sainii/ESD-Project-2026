package com.iiitb.erp.controller;

import com.iiitb.erp.dto.CurrentUserDto;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.core.oidc.user.OidcUser;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api")
public class AuthController {

    /** Who is logged in, and with which role. The React app calls this on load. */
    @GetMapping("/me")
    public CurrentUserDto me(@AuthenticationPrincipal OidcUser user, Authentication authentication) {
        String role = authentication.getAuthorities().stream()
                .map(GrantedAuthority::getAuthority)
                .filter(a -> a.startsWith("ROLE_"))
                .map(a -> a.substring("ROLE_".length()))
                .findFirst()
                .orElse("NONE");
        return new CurrentUserDto(user.getEmail(), user.getFullName(), user.getPicture(), role);
    }
}
