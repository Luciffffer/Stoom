package be.kdg.ipj3.platform.backend.common.application.email.TemplateData;

public record OrderConfirmationTemplateData(
        String email,
        String firstName,
        String lastName,
        String gameTitle,
        String gameDescription,
        String gamePrice,
        String gameBannerUrl,
        String orderId,
        String subtotal,
        String discount,
        String total
) {}
