package be.kdg.ipj3.platform.backend.user.profile.api.web.dtos;

public record EditUserDto(
        String email,
        String username,
        String firstName,
        String lastName) {
}