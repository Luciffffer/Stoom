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
}