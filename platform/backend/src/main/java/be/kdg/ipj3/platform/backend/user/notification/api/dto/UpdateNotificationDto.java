package be.kdg.ipj3.platform.backend.user.notification.api.dto;

/**
 * DTO for updating notification properties.
 * Currently only supports marking as read. :)
 */
public record UpdateNotificationDto(
        boolean read
) {}
