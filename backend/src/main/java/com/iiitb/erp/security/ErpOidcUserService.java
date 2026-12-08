package com.iiitb.erp.security;

import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.oauth2.client.oidc.userinfo.OidcUserRequest;
import org.springframework.security.oauth2.client.oidc.userinfo.OidcUserService;
import org.springframework.security.oauth2.core.OAuth2AuthenticationException;
import org.springframework.security.oauth2.core.OAuth2Error;
import org.springframework.security.oauth2.core.oidc.user.DefaultOidcUser;
import org.springframework.security.oauth2.core.oidc.user.OidcUser;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * Called by Spring Security right after Google login succeeds.
 * Loads the Google profile, then attaches OUR role (ROLE_ADMIN / ROLE_USER).
 * Throwing here aborts the login -> failure handler redirects to /login?error=...
 */
@Component
public class ErpOidcUserService extends OidcUserService {

    private final UserRoleService userRoleService;

    public ErpOidcUserService(UserRoleService userRoleService) {
        this.userRoleService = userRoleService;
    }

    @Override
    public OidcUser loadUser(OidcUserRequest userRequest) throws OAuth2AuthenticationException {
        OidcUser googleUser = super.loadUser(userRequest);
        String email = googleUser.getEmail();
        if (email == null || !Boolean.TRUE.equals(googleUser.getEmailVerified())) {
            String msg = "Your Google account has no verified email address";
            throw new OAuth2AuthenticationException(new OAuth2Error("access_denied", msg, null), msg);
        }
        AppRole role = userRoleService.resolveRole(email);
        return new DefaultOidcUser(
                List.of(new SimpleGrantedAuthority(role.authority())),
                googleUser.getIdToken(),
                googleUser.getUserInfo(),
                "email");
    }
}
