package be.kdg.ipj3.platform.backend.common.application.email;

import be.kdg.ipj3.platform.backend.common.application.email.templatedata.NotificationEmailTemplateData;
import be.kdg.ipj3.platform.backend.common.application.email.templatedata.OrderConfirmationTemplateData;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.stereotype.Service;

@Service
public class EmailService {

    private static final Logger log = LogManager.getLogger(EmailService.class);
    private final EmailSender emailSender;
    private final SendGridTemplateProperties templates;

    public EmailService(
            EmailSender emailSender,
            SendGridTemplateProperties templates) {
        this.emailSender = emailSender;
        this.templates = templates;
    }

    public void sendOrderConfirmation(String email, OrderConfirmationTemplateData data) {
        log.info("Sending order confirmation email to {}", email);
        emailSender.sendSingleTemplateEmailAsync(
                email,
                templates.getOrderConfirmation(),
                data,
                null);
    }

    public void sendNotificationEmail(String email, NotificationEmailTemplateData data) {
        log.info("Sending notification email to {}", email);
        emailSender.sendSingleTemplateEmailAsync(
                email,
                templates.getNotification(),
                data,
                null);
    }
}
