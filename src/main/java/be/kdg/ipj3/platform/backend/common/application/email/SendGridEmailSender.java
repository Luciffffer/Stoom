package be.kdg.ipj3.platform.backend.common.application.email;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.sendgrid.*;
import com.sendgrid.helpers.mail.Mail;
import com.sendgrid.helpers.mail.objects.Email;
import com.sendgrid.helpers.mail.objects.Personalization;
import jakarta.annotation.PostConstruct;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Profile;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;


import org.springframework.beans.factory.annotation.Value;

import java.util.Map;
import java.util.concurrent.CompletableFuture;

@Component
@ConditionalOnProperty(name = "email.sender", havingValue = "sendgrid")
public class SendGridEmailSender implements EmailSender {

    private static final Logger log = LogManager.getLogger(SendGridEmailSender.class);

    private final String apiKey;
    private final String senderEmail;
    private final boolean enabled;

    public SendGridEmailSender(
            @Value("${email.sendgrid.api-key:}") String apiKey, // fallback to empty string
            @Value("${email.sender-email:}") String senderEmail // fallback to empty string
    ) {
        this.apiKey = apiKey;
        this.senderEmail = senderEmail;
        this.enabled = !apiKey.isBlank() && !senderEmail.isBlank();
    }

    @PostConstruct
    private void checkConfiguration() {
        if (!enabled) {
            log.warn("SendGridEmailSender is disabled because API key or sender email is missing.");
        }
    }

    @Async
    @Override
    public CompletableFuture<Boolean> sendSingleTemplateEmailAsync(
            String to,
            String templateId,
            Object dynamicData,
            String bcc
    ) {
        if (!enabled) {
            log.warn("Skipping email send because SendGrid is not properly configured.");
            return CompletableFuture.completedFuture(false);
        }

        try {
            SendGrid client = new SendGrid(apiKey);

            Email from = new Email(senderEmail, senderEmail);
            Email toEmail = new Email(to);

            Mail mail = new Mail();
            mail.setFrom(from);
            mail.setTemplateId(templateId);

            Personalization personalization = new Personalization();
            personalization.addTo(toEmail);

            if (bcc != null && !bcc.isBlank()) {
                personalization.addBcc(new Email(bcc));
            }

            // dynamic template data
            mail.addPersonalization(personalization);

            ObjectMapper mapper = new ObjectMapper();
            Map<String, Object> dynamicDataMap = mapper.convertValue(dynamicData, Map.class);

            dynamicDataMap.forEach(personalization::addDynamicTemplateData);


            Request request = new Request();
            request.setMethod(Method.POST);
            request.setEndpoint("mail/send");
            request.setBody(mail.build());

            Response response = client.api(request);

            boolean success = response.getStatusCode() >= 200 && response.getStatusCode() < 300;
            if (!success) {
                log.error("SendGrid responded with status {}: {}", response.getStatusCode(), response.getBody());
            }
            return CompletableFuture.completedFuture(success);

        } catch (Exception e) {
            e.printStackTrace();
            log.error("Failed to send email via SendGrid", e);
            return CompletableFuture.completedFuture(false);
        }
    }
}
