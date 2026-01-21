package be.kdg.ipj3.platform.backend.user.profile.infrastructure.identity.dto;

import be.kdg.ipj3.platform.backend.user.profile.domain.User;

public record IdentityUserUpdate(
        String username,
        String email,
        String firstName,
        String lastName) {

    public static IdentityUserUpdate fromDomain(User user) {
        return new IdentityUserUpdate(user.getUsername().username(), user.getEmail().email(), user.getName().firstName(), user.getName().lastName());
    }
}