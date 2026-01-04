package be.kdg.ipj3.platform.backend.user.profile.api.web.dtos;

import be.kdg.ipj3.platform.backend.user.profile.domain.Visibility;

public record EditUserDto(
        String email,
        String username,
        String firstName,
        String lastName,
        Visibility favouritesVisibility,
        Visibility achievementsVisibility,
        boolean inAppNotificationsEnabled,
        boolean emailNotificationsEnabled
) {
}