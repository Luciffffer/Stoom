package be.kdg.ipj3.platform.backend.common.api.security;

import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.stereotype.Component;

import java.util.UUID;

@Component
public class AuthenticatedUserProvider {

    public UUID getUserId() {
        Jwt jwt = getJwt();
        return UUID.fromString(jwt.getClaimAsString("sub"));
    }

    public String getUserEmail() {
        Jwt jwt = getJwt();
        return jwt.getClaimAsString("email");
    }

    public String getUsername() {
        Jwt jwt = getJwt();
        return jwt.getClaimAsString("preferred_username");
    }

    public String getUserFirstName() {
        Jwt jwt = getJwt();
        return jwt.getClaimAsString("given_name");
    }

    public String getUserLastName() {
        Jwt jwt = getJwt();
        return jwt.getClaimAsString("family_name");
    }

    private Jwt getJwt() {
        return (Jwt) SecurityContextHolder.getContext().getAuthentication().getPrincipal();
    }

    public UUID getUserIdNullSafe() {
        Jwt jwt = getJwtNullSafe();
        return jwt != null ? UUID.fromString(jwt.getClaimAsString("sub")) : null;
    }

    /**
     * Returns the JWT token of the authenticated user, or null if no user is authenticated.
     */
    private Jwt getJwtNullSafe() {
        var auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || !auth.isAuthenticated() || auth instanceof org.springframework.security.authentication.AnonymousAuthenticationToken) {
            return null;
        }

        Object principal = auth.getPrincipal();
        return principal instanceof Jwt jwt ? jwt : null;
    }
}