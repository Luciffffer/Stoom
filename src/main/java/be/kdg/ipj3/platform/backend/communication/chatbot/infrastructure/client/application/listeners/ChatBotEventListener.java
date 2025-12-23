package be.kdg.ipj3.platform.backend.communication.chatbot.infrastructure.client.application.listeners;

import be.kdg.ipj3.platform.backend.communication.chatbot.infrastructure.client.application.ChatBotService;
import be.kdg.ipj3.platform.backend.communication.chatbot.infrastructure.client.dtos.FileUploadResponseDto;
import be.kdg.ipj3.platform.backend.communication.internalapi.ChatBotApi;
import be.kdg.ipj3.platform.backend.game.internalapi.GameApi;
import be.kdg.ipj3.platform.backend.game.internalapi.GameId;
import be.kdg.ipj3.platform.backend.game.internalapi.events.GameRulesCreatedModuleEvent;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.context.event.EventListener;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;

@Component
public class ChatBotEventListener {

    private static final Logger log = LogManager.getLogger(ChatBotEventListener.class);
    private final ChatBotService chatBotService;


    public ChatBotEventListener(ChatBotService chatBotService) {
        this.chatBotService = chatBotService;
    }

    /**
     * We need to handle the event after the previous transaction is committed so the game is persisted.
     * When using @TransactionalEventListener with AFTER_COMMIT and REQUIRES_NEW, it creates a new transaction
     * but spring modulith persists it to the database with a max json payload size of 255 characters.
     * To avoid this limitation, we manually register a synchronization to run after commit.
     */
    @EventListener
    public void handleGameRulesUpload(GameRulesCreatedModuleEvent event) {
        if (TransactionSynchronizationManager.isActualTransactionActive()) {
            TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
                @Override
                public void afterCommit() {
                    uploadGameRules(event);
                }
            });
        } else {
            uploadGameRules(event);
        }

    }

    private void uploadGameRules(GameRulesCreatedModuleEvent event) {
        log.info("Received game rules upload event for game {}", event.getGameId());

        try {
            // Delete existing document if present
            if (event.getExistingDocumentId() != null && !event.getExistingDocumentId().isEmpty()) {
                try {
                    chatBotService.deleteDocument(event.getExistingDocumentId());
                    log.info("Deleted existing game rules document with ID {} for game {}", event.getExistingDocumentId(), event.getGameId());
                } catch (Exception e) {
                    log.error("Failed to delete existing document {} for game {}", event.getExistingDocumentId(), event.getGameId(), e);
                    // Optionally continue or return depending on policy
                }
            }
            else{
                log.info("No existing document to delete for game {}", event.getGameId());
            }

            // Upload new rules
            String filename = "rules_" + event.getGameId() + ".txt";
            FileUploadResponseDto response = chatBotService.uploadGameRules(event.getGameRules(), filename, event.getGameId());
            log.info("Uploaded game rules for game {} with documentId {}", event.getGameId(), response.data().documentId());
        } catch (Exception e) {
            log.error("Failed to handle game rules upload for game {}", event.getGameId(), e);
            // optionally add retry mechanism or save failed event to DB for later
        }

    }
}
