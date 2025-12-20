package be.kdg.ipj3.platform.backend.common.application.email;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Profile;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;

import java.util.concurrent.CompletableFuture;


@Component
@ConditionalOnProperty(name = "email.sender", havingValue = "console", matchIfMissing = true)
public class ConsoleEmailSender implements EmailSender {
    private static final Logger log = LogManager.getLogger(ConsoleEmailSender.class);

    @Async
    @Override
    public CompletableFuture<Boolean> sendSingleTemplateEmailAsync(
            String to,
            String templateId,
            Object dynamicData,
            String bcc
    ) {
        log.info("Simulating email send via console output.");
        StringBuilder msg = new StringBuilder();

        msg.append("╔════════════════════════════════════════════════════════════╗\n");
        msg.append("║                        CONSOLE MAIL                        ║\n");
        msg.append("╠════════════════════════════════════════════════════════════╣\n");
        msg.append("To: ").append(to).append("\n");
        msg.append("TemplateId: ").append(templateId).append("\n");
        msg.append("Bcc: ").append(bcc).append("\n");
        msg.append("────────────────────────────────────────────────────────────\n");
        msg.append(dynamicData).append("\n");
        msg.append("╚════════════════════════════════════════════════════════════╝\n");

        log.info(msg);

        return CompletableFuture.completedFuture(true);
    }
}