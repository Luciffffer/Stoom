package be.kdg.ipj3.platform.backend.user.internalapi;

import java.util.UUID;

public record UserView(
        UUID id,
        String email,
        String username,
        String firstName,
        String lastName,
        String avatarUrl
) { }
