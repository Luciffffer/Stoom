package be.kdg.ipj3.platform.backend.common.application.email;

import java.util.concurrent.CompletableFuture;

public interface EmailSender {
    CompletableFuture<Boolean> sendSingleTemplateEmailAsync(
            String to,
            String templateId,
            Object dynamicData,
            String bcc
    );
}
