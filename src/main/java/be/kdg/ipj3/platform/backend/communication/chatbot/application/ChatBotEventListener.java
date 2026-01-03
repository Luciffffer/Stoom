package be.kdg.ipj3.platform.backend.communication.chatbot.application;

import be.kdg.ipj3.platform.backend.common.infrastructure.websockets.WebSocketMessagePublisher;
import be.kdg.ipj3.platform.backend.common.infrastructure.websockets.WebSocketTopics;
import be.kdg.ipj3.platform.backend.communication.chat.application.events.AiChatMessageCreatedEvent;
import be.kdg.ipj3.platform.backend.communication.chat.web.api.dtos.MessageDto;
import be.kdg.ipj3.platform.backend.communication.chatbot.infrastructure.client.dtos.FileUploadResponseDto;
import be.kdg.ipj3.platform.backend.game.api.events.GameRulesCreatedModuleEvent;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.context.event.EventListener;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.UUID;

@Component
public class ChatBotEventListener {

    private static final Logger log = LogManager.getLogger(ChatBotEventListener.class);
    private final ChatBotService chatBotService;
    private final WebSocketMessagePublisher messagePublisher;

    public ChatBotEventListener(ChatBotService chatBotService, WebSocketMessagePublisher messagePublisher) {
        this.chatBotService = chatBotService;
        this.messagePublisher = messagePublisher;
    }

    @Async
    @EventListener
    public void handleAiChatMessageCreated(AiChatMessageCreatedEvent event) {
        try {
            // Log the incoming message
            log.info("Processing AI chat message for user {}",event.message());

            // Send the message to the ChatBot API
            String reply;
            MessageDto message;
            try{
                reply = chatBotService.sendMessage(event.message().content());
                log.info("ChatBot reply  {}", reply);
                message = MessageDto.from(UUID.randomUUID(), event.message().conversationId().id(), "aibot", reply, LocalDateTime.now());
            }
            catch (Exception e) {
                log.error("Error while communicating with ChatBot API for conversation {}: {}", event.message().conversationId(), e.getMessage());
                message = MessageDto.from(
                        UUID.randomUUID(),
                        event.message().conversationId().id(),
                        "aibot",
                        "Sorry, I'm having trouble responding right now.",
                        LocalDateTime.now()
                );
            }

            messagePublisher.publish(
                    WebSocketTopics.conversation(event.message().conversationId().id()),
                    message
            );

        } catch (Exception e) {
            log.error("Failed to process AI chat message for conversation {}: {}", event.message().conversationId(), event.message(), e);
        }
    }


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
        log.info("Received game rules upload event for game {}", event.gameId());

        try {
            // Delete existing document if present
            if (event.existingDocumentId() != null && !event.existingDocumentId().isEmpty()) {
                try {
                    chatBotService.deleteDocument(event.existingDocumentId());
                    log.info("Deleted existing game rules document with ID {} for game {}", event.existingDocumentId(), event.gameId());
                } catch (Exception e) {
                    log.error("Failed to delete existing document {} for game {}", event.existingDocumentId(), event.gameId(), e);
                    // Optionally continue or return depending on policy
                }
            }
            else{
                log.info("No existing document to delete for game {}", event.gameId());
            }

            // Upload new rules
            String timestamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss"));
            String filename = "rules_" + event.gameId().value() + "_" + timestamp + ".txt";
            FileUploadResponseDto response = chatBotService.uploadGameRules(event.gameRules(), filename, event.gameId());
            log.info("Uploaded game rules for game {} with documentId {}", event.gameId(), response.data().documentId());
        } catch (Exception e) {
            log.error("Failed to handle game rules upload for game {}", event.gameId(), e);
            // optionally add retry mechanism or save failed event to DB for later
        }

    }
}
