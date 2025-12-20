package be.kdg.ipj3.platform.backend.common.application.email;

import org.springframework.context.annotation.Profile;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;

import java.util.concurrent.CompletableFuture;

@Component
@Profile("console")
public class ConsoleEmailSender implements EmailSender {

    @Async
    @Override
    public CompletableFuture<Boolean> sendSingleTemplateEmailAsync(
            String to,
            String templateId,
            Object dynamicData,
            String bcc
    ) {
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

        System.out.println(msg);

        return CompletableFuture.completedFuture(true);
    }
}
