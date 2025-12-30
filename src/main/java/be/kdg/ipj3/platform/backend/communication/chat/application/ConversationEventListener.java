package be.kdg.ipj3.platform.backend.communication.chat.application;

import be.kdg.ipj3.platform.backend.common.domain.exception.NotFoundException;
import be.kdg.ipj3.platform.backend.common.infrastructure.websockets.WebSocketMessagePublisher;
import be.kdg.ipj3.platform.backend.common.infrastructure.websockets.WebSocketTopics;
import be.kdg.ipj3.platform.backend.communication.chat.domain.conversation.Conversation;
import be.kdg.ipj3.platform.backend.communication.chat.domain.conversation.ParticipantLeftConversationEvent;
import be.kdg.ipj3.platform.backend.communication.chat.domain.conversation.ConversationRepository;
import be.kdg.ipj3.platform.backend.communication.chat.domain.message.Message;
import be.kdg.ipj3.platform.backend.communication.chat.web.api.dtos.MessageDto;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

@Service
@Transactional
public class ConversationEventListener {
    private final ConversationRepository conversationRepository;
    private final WebSocketMessagePublisher messagePublisher;
    private final MessageService messageService;

    public ConversationEventListener(ConversationRepository conversationRepository, WebSocketMessagePublisher messagePublisher, MessageService messageService) {
        this.conversationRepository = conversationRepository;
        this.messagePublisher = messagePublisher;
        this.messageService = messageService;
    }

    private static final Logger log = LogManager.getLogger(ConversationEventListener.class);

    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void handleParticipantLeftConversation(ParticipantLeftConversationEvent event) {
        log.info("Handling ParticipantLeftConversationEvent for conversation ID {} & user ID {}", event.getConversationId(), event.getParticipantId());

        // See if conversation exists
        Conversation conversation = conversationRepository.findById(event.getConversationId())
                .orElseThrow(() -> new NotFoundException("Conversation not found for ID: " + event.getConversationId().id()));

        // Publish left message
        Message message = messageService.addLeftMessageToConversation(event.getParticipantId(), event.getConversationId());
        MessageDto messageDto = MessageDto.from(message);

        messagePublisher.publish(WebSocketTopics.conversation(event.getConversationId().id()), messageDto);

        // Delete conversation if only 1 participant left
        if(conversation.getParticipants().size() == 1){
            conversationRepository.delete(conversation);
        }

    }
}