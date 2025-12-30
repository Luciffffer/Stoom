package be.kdg.ipj3.platform.backend.communication.chat.application;

import be.kdg.ipj3.platform.backend.common.domain.exception.NotFoundException;
import be.kdg.ipj3.platform.backend.common.infrastructure.websockets.WebSocketMessagePublisher;
import be.kdg.ipj3.platform.backend.common.infrastructure.websockets.WebSocketTopics;
import be.kdg.ipj3.platform.backend.communication.chat.domain.conversation.Conversation;
import be.kdg.ipj3.platform.backend.communication.chat.domain.conversation.ParticipantLeftConversationEvent;
import be.kdg.ipj3.platform.backend.communication.chat.domain.conversation.ConversationRepository;
import be.kdg.ipj3.platform.backend.communication.chat.domain.message.Message;
import be.kdg.ipj3.platform.backend.communication.chat.web.api.dtos.MessageDto;
import be.kdg.ipj3.platform.backend.communication.internalapi.ConversationId;
import be.kdg.ipj3.platform.backend.user.internalapi.UserId;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ConversationEventListenerTest {

    @Mock private ConversationRepository conversationRepository;
    @Mock private WebSocketMessagePublisher messagePublisher;
    @Mock private MessageService messageService;

    @InjectMocks private ConversationEventListener sut;

    private ParticipantLeftConversationEvent event;
    private Conversation conversation;

    @BeforeEach
    void setUp() {
        ConversationId conversationId = ConversationId.create();
        UserId participantId = UserId.create();
        event = new ParticipantLeftConversationEvent(conversationId, participantId);
        conversation = mock(Conversation.class);
    }

    private Message createMockMessage(ConversationId conversationId) {
        Message message = mock(Message.class);

        // Mock MessageId
        var messageId = mock(be.kdg.ipj3.platform.backend.communication.chat.domain.message.MessageId.class);
        given(message.getId()).willReturn(messageId);
        given(messageId.id()).willReturn(UUID.randomUUID());

        // Mock ConversationId
        var messageConversationId = mock(ConversationId.class);
        given(message.getConversationId()).willReturn(messageConversationId);
        given(messageConversationId.id()).willReturn(conversationId.id());

        // Mock SenderId
        var senderId = mock(UserId.class);
        given(message.getSenderId()).willReturn(senderId);
        given(senderId.id()).willReturn(UUID.randomUUID());

        return message;
    }

    @Nested
    class HandleParticipantLeftConversationTests {

        @Test
        void shouldPublishLeftMessageWhenParticipantLeaves() {
            // Arrange
            Message message = createMockMessage(event.getConversationId());
            UserId otherParticipant = UserId.create();

            given(conversationRepository.findById(event.getConversationId()))
                    .willReturn(Optional.of(conversation));
            given(conversation.getParticipants()).willReturn(List.of(otherParticipant, event.getParticipantId()));
            given(messageService.addLeftMessageToConversation(event.getParticipantId(), event.getConversationId()))
                    .willReturn(message);

            // Act
            sut.handleParticipantLeftConversation(event);

            // Assert
            verify(messageService).addLeftMessageToConversation(event.getParticipantId(), event.getConversationId());
            verify(messagePublisher).publish(eq(WebSocketTopics.conversation(event.getConversationId().id())), any(MessageDto.class));
            verify(conversationRepository, never()).delete(conversation);
        }

        @Test
        void shouldDeleteConversationIfOnlyOneParticipantLeft() {
            // Arrange
            Message message = createMockMessage(event.getConversationId());

            given(conversationRepository.findById(event.getConversationId()))
                    .willReturn(Optional.of(conversation));
            given(conversation.getParticipants()).willReturn(List.of(event.getParticipantId()));
            given(messageService.addLeftMessageToConversation(event.getParticipantId(), event.getConversationId()))
                    .willReturn(message);

            // Act
            sut.handleParticipantLeftConversation(event);

            // Assert
            verify(conversationRepository).delete(conversation);
            verify(messagePublisher).publish(eq(WebSocketTopics.conversation(event.getConversationId().id())), any(MessageDto.class));
        }

        @Test
        void shouldThrowNotFoundExceptionWhenConversationDoesNotExist() {
            // Arrange
            given(conversationRepository.findById(event.getConversationId()))
                    .willReturn(Optional.empty());

            // Act + Assert
            assertThatThrownBy(() -> sut.handleParticipantLeftConversation(event))
                    .isInstanceOf(NotFoundException.class);
        }
    }
}