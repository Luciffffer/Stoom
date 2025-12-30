package be.kdg.ipj3.platform.backend.communication.chat.application;

import be.kdg.ipj3.platform.backend.common.domain.exception.NotFoundException;
import be.kdg.ipj3.platform.backend.common.infrastructure.websockets.WebSocketTopics;
import be.kdg.ipj3.platform.backend.communication.chat.domain.conversation.Conversation;
import be.kdg.ipj3.platform.backend.communication.chat.domain.conversation.ConversationLastParticipantLeftEvent;
import be.kdg.ipj3.platform.backend.communication.chat.domain.conversation.ConversationRepository;
import be.kdg.ipj3.platform.backend.lobby.lobby.api.dto.LobbyDto;
import be.kdg.ipj3.platform.backend.lobby.lobby.domain.lobby.Lobby;
import be.kdg.ipj3.platform.backend.lobby.lobby.domain.lobby.events.LobbyMergedEvent;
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

    public ConversationEventListener(ConversationRepository conversationRepository) {
        this.conversationRepository = conversationRepository;
    }

    private static final Logger log = LogManager.getLogger(ConversationEventListener.class);

    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void handLastParticipantLeft(ConversationLastParticipantLeftEvent event) {
        log.info("Handling ConversationLastParticipantLeftEvent for conversation ID {}", event.getConversationId());

        // See if conversation exists
        Conversation conversation = conversationRepository.findById(event.getConversationId())
                .orElseThrow(() -> new NotFoundException("Conversation not found for ID: " + event.getConversationId().id()));

        // Delete conversation
        conversationRepository.delete(conversation);
    }
}