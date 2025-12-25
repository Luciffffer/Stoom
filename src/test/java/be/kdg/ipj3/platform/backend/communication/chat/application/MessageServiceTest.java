package be.kdg.ipj3.platform.backend.communication.chat.application;

import be.kdg.ipj3.platform.backend.common.domain.exception.ForbiddenException;
import be.kdg.ipj3.platform.backend.common.domain.exception.NotFoundException;
import be.kdg.ipj3.platform.backend.communication.chat.application.events.AiChatMessageCreatedEvent;
import be.kdg.ipj3.platform.backend.communication.chat.domain.conversation.Conversation;
import be.kdg.ipj3.platform.backend.communication.chat.domain.conversation.ConversationRepository;
import be.kdg.ipj3.platform.backend.communication.chat.domain.conversation.ConversationType;
import be.kdg.ipj3.platform.backend.communication.chat.domain.message.Message;
import be.kdg.ipj3.platform.backend.communication.chat.domain.message.MessageId;
import be.kdg.ipj3.platform.backend.communication.chat.domain.message.MessageRepository;
import be.kdg.ipj3.platform.backend.communication.internalapi.ConversationId;
import be.kdg.ipj3.platform.backend.user.internalapi.UserId;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.context.ApplicationEventPublisher;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class MessageServiceTest {

    @Mock private MessageRepository messageRepository;
    @Mock private ConversationRepository conversationRepository;
    @Mock private ApplicationEventPublisher eventPublisher;

    @InjectMocks private MessageService sut;

    private UserId userA;
    private ConversationId conversationId;

    @BeforeEach
    void setUp() {
        userA = UserId.create();
        conversationId = ConversationId.create();
    }

    @Nested
    class GetMessagesAscTests {

        @Test
        void shouldReturnMessagesInAscendingOrder() {
            Conversation conversation = mock(Conversation.class);
            Message m1 = mock(Message.class);
            Message m2 = mock(Message.class);
            Message m3 = mock(Message.class);

            given(conversationRepository.findById(conversationId))
                    .willReturn(Optional.of(conversation));
            given(conversation.isParticipant(userA)).willReturn(true);

            // Repository returns DESC
            given(messageRepository.findLatestMessagesDesc(conversationId, 3))
                    .willReturn(List.of(m3, m2, m1));

            List<Message> result =
                    sut.getMessagesAsc(userA, conversationId, 3, Optional.empty());

            // Service returns ASC
            assertThat(result).containsExactly(m1, m2, m3);
        }

        @Test
        void shouldThrowForbiddenWhenUserNotParticipant() {
            Conversation conversation = mock(Conversation.class);

            given(conversationRepository.findById(conversationId))
                    .willReturn(Optional.of(conversation));
            given(conversation.isParticipant(userA)).willReturn(false);

            assertThatThrownBy(() ->
                    sut.getMessagesAsc(userA, conversationId, 50, Optional.empty())
            ).isInstanceOf(ForbiddenException.class);
        }

        @Test
        void shouldThrowWhenConversationNotFound() {
            given(conversationRepository.findById(conversationId))
                    .willReturn(Optional.empty());

            assertThatThrownBy(() ->
                    sut.getMessagesAsc(userA, conversationId, 50, Optional.empty())
            ).isInstanceOf(NotFoundException.class);
        }

        @Test
        void shouldReturnMessagesBeforeCursor() {
            Conversation conversation = mock(Conversation.class);
            MessageId cursorId = MessageId.create();
            Message cursorMessage = mock(Message.class);
            Message olderMessage = mock(Message.class);

            given(conversationRepository.findById(conversationId))
                    .willReturn(Optional.of(conversation));
            given(conversation.isParticipant(userA)).willReturn(true);

            given(messageRepository.findById(cursorId))
                    .willReturn(Optional.of(cursorMessage));
            given(messageRepository.findMessagesBeforeDesc(conversationId, cursorMessage, 10))
                    .willReturn(List.of(olderMessage));

            List<Message> result =
                    sut.getMessagesAsc(userA, conversationId, 10, Optional.of(cursorId));

            assertThat(result).containsExactly(olderMessage);

            verify(messageRepository, never())
                    .findLatestMessagesDesc(any(), anyInt());
        }

        @Test
        void shouldThrowWhenCursorMessageNotFound() {
            Conversation conversation = mock(Conversation.class);
            MessageId cursorId = MessageId.create();

            given(conversationRepository.findById(conversationId))
                    .willReturn(Optional.of(conversation));
            given(conversation.isParticipant(userA)).willReturn(true);
            given(messageRepository.findById(cursorId))
                    .willReturn(Optional.empty());

            assertThatThrownBy(() ->
                    sut.getMessagesAsc(userA, conversationId, 10, Optional.of(cursorId))
            ).isInstanceOf(IllegalArgumentException.class);
        }
    }

    @Nested
    class AddMessageToConversationTests {

        private final String content = "Test message";

        @Test
        void shouldSaveMessageForDirectConversation() {
            Conversation conversation = mock(Conversation.class);

            given(conversationRepository.findById(conversationId))
                    .willReturn(Optional.of(conversation));
            given(conversation.isParticipant(userA)).willReturn(true);
            given(conversation.getType()).willReturn(ConversationType.DIRECT);

            Message result =
                    sut.addMessageToConversation(content, userA, conversationId);

            assertThat(result.getContent()).isEqualTo(content);
            verify(messageRepository).save(result);
            verify(eventPublisher, never()).publishEvent(any());
        }

        @Test
        void shouldSaveMessageForGroupConversation() {
            Conversation conversation = mock(Conversation.class);

            given(conversationRepository.findById(conversationId))
                    .willReturn(Optional.of(conversation));
            given(conversation.isParticipant(userA)).willReturn(true);
            given(conversation.getType()).willReturn(ConversationType.GROUP);

            Message result =
                    sut.addMessageToConversation(content, userA, conversationId);

            verify(messageRepository).save(result);
            verify(eventPublisher, never()).publishEvent(any());
            assertThat(result).isNotNull();
        }

        @Test
        void shouldPublishEventForAIBotConversation() {
            Conversation conversation = mock(Conversation.class);

            given(conversationRepository.findById(conversationId))
                    .willReturn(Optional.of(conversation));
            given(conversation.isParticipant(userA)).willReturn(true);
            given(conversation.getType()).willReturn(ConversationType.AIBOT);

            Message result =
                    sut.addMessageToConversation(content, userA, conversationId);

            verify(eventPublisher)
                    .publishEvent(any(AiChatMessageCreatedEvent.class));
            verify(messageRepository, never()).save(any());
            assertThat(result).isNotNull();
        }

        @Test
        void shouldThrowForbiddenWhenUserNotParticipant() {
            Conversation conversation = mock(Conversation.class);

            given(conversationRepository.findById(conversationId))
                    .willReturn(Optional.of(conversation));
            given(conversation.isParticipant(userA)).willReturn(false);

            assertThatThrownBy(() ->
                    sut.addMessageToConversation(content, userA, conversationId)
            ).isInstanceOf(ForbiddenException.class);

            verifyNoInteractions(messageRepository, eventPublisher);
        }

        @Test
        void shouldThrowWhenConversationNotFound() {
            given(conversationRepository.findById(conversationId))
                    .willReturn(Optional.empty());

            assertThatThrownBy(() ->
                    sut.addMessageToConversation(content, userA, conversationId)
            ).isInstanceOf(NotFoundException.class);

            verifyNoInteractions(messageRepository, eventPublisher);
        }
    }

    @Nested
    class ExistsOlderMessageTests {

        @Test
        void shouldReturnTrueWhenOlderMessageExists() {
            MessageId messageId = MessageId.create();

            given(messageRepository.existsOlderMessage(conversationId, messageId))
                    .willReturn(true);

            boolean result =
                    sut.existsOlderMessage(conversationId, messageId);

            assertThat(result).isTrue();
        }

        @Test
        void shouldReturnFalseWhenNoOlderMessageExists() {
            MessageId messageId = MessageId.create();

            given(messageRepository.existsOlderMessage(conversationId, messageId))
                    .willReturn(false);

            boolean result =
                    sut.existsOlderMessage(conversationId, messageId);

            assertThat(result).isFalse();
        }
    }
}
