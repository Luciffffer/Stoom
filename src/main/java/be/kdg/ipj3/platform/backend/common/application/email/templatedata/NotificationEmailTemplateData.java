package be.kdg.ipj3.platform.backend.common.application.email.templatedata;

public record NotificationEmailTemplateData(
        String recipientName,
        String notificationTitle,
        String notificationMessage,
        String notificationType,
        String platformUrl) {
}
