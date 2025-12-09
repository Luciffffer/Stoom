package be.kdg.ipj3.platform.backend.communication.chat.application;

import be.kdg.ipj3.platform.backend.common.domain.exception.ForbiddenException;
import be.kdg.ipj3.platform.backend.common.domain.exception.NotFoundException;
import be.kdg.ipj3.platform.backend.communication.chat.domain.conversation.Conversation;
import be.kdg.ipj3.platform.backend.communication.chat.domain.conversation.ConversationId;
import be.kdg.ipj3.platform.backend.communication.chat.domain.conversation.ConversationRepository;
import be.kdg.ipj3.platform.backend.communication.chat.domain.message.Message;
import be.kdg.ipj3.platform.backend.communication.chat.domain.message.MessageId;
import be.kdg.ipj3.platform.backend.communication.chat.domain.message.MessageRepository;
import be.kdg.ipj3.platform.backend.communication.common.domain.UserId;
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

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class MessageServiceTest {

    @Mock private MessageRepository messageRepository;
    @Mock private ConversationRepository conversationRepository;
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
        void shouldReturnAllMessagesWhenNoLimitOrBeforeId() {
            // Arrange
            Conversation conversation = mock(Conversation.class);
            Message message = mock(Message.class);

            given(conversationRepository.findById(conversationId))
                    .willReturn(Optional.of(conversation));
            given(conversation.isParticipant(userA)).willReturn(true);
            given(messageRepository.findLatestMessagesDesc(conversationId, 50))
                    .willReturn(List.of(message));

            // Act
            List<Message> result = sut.getMessagesAsc(userA, conversationId, 50, Optional.empty());

            // Assert
            assertThat(result).hasSize(1).contains(message);
        }

        @Test
        void shouldThrowForbiddenWhenUserNotParticipant() {
            // Arrange
            Conversation conversation = mock(Conversation.class);
            given(conversationRepository.findById(conversationId))
                    .willReturn(Optional.of(conversation));
            given(conversation.isParticipant(userA)).willReturn(false);

            // Act + Assert
            assertThatThrownBy(() -> sut.getMessagesAsc(userA, conversationId, 50, Optional.empty()))
                    .isInstanceOf(ForbiddenException.class)
                    .hasMessageContaining("not allowed");
        }

        @Test
        void shouldThrowWhenConversationNotFound() {
            // Arrange
            given(conversationRepository.findById(conversationId)).willReturn(Optional.empty());

            // Act + Assert
            assertThatThrownBy(() -> sut.getMessagesAsc(userA, conversationId, 50, Optional.empty()))
                    .isInstanceOf(NotFoundException.class)
                    .hasMessageContaining("not found");
        }

        @Test
        void shouldReturnLimitedMessages() {
            // Arrange
            Conversation conversation = mock(Conversation.class);
            Message message = mock(Message.class);

            given(conversationRepository.findById(conversationId))
                    .willReturn(Optional.of(conversation));
            given(conversation.isParticipant(userA)).willReturn(true);
            given(messageRepository.findLatestMessagesDesc(conversationId, 10))
                    .willReturn(List.of(message));

            // Act
            List<Message> result = sut.getMessagesAsc(userA, conversationId, 10, Optional.empty());

            // Assert
            assertThat(result).hasSize(1).contains(message);
        }

        @Test
        void shouldReturnMessagesBeforeGivenId() {
            // Arrange
            Conversation conversation = mock(Conversation.class);
            MessageId beforeId = MessageId.create();
            Message cursorMessage = mock(Message.class);
            List<Message> messagesBefore = List.of(cursorMessage); // messages returned by findMessagesBeforeDesc

            given(conversationRepository.findById(conversationId))
                    .willReturn(Optional.of(conversation));
            given(conversation.isParticipant(userA)).willReturn(true);

            // Mock repository to return the cursor message
            given(messageRepository.findById(beforeId))
                    .willReturn(Optional.of(cursorMessage));

            // Mock repository to return messages before the cursor
            given(messageRepository.findMessagesBeforeDesc(conversationId, cursorMessage, 50))
                    .willReturn(messagesBefore);

            // Act
            List<Message> result = sut.getMessagesAsc(userA, conversationId, 50, Optional.of(beforeId));

            // Assert
            assertThat(result).hasSize(1);
            assertThat(result).containsExactlyElementsOf(messagesBefore);
        }

    }

    @Nested
    class AddMessageToConversationTests {

        private final String validContent = "Test message";

        @Test
        void shouldAddMessageWhenUserIsParticipant() {
            // Arrange
            Conversation conversation = mock(Conversation.class);
            given(conversationRepository.findById(conversationId))
                    .willReturn(Optional.of(conversation));
            given(conversation.isParticipant(userA)).willReturn(true);

            // Act
            Message result = sut.addMessageToConversation(validContent, userA, conversationId);

            // Assert
            assertThat(result).isNotNull();
            assertThat(result.getContent()).isEqualTo(validContent);
            verify(messageRepository).save(result);
        }

        @Test
        void shouldThrowForbiddenWhenUserNotParticipant() {
            // Arrange
            Conversation conversation = mock(Conversation.class);
            given(conversationRepository.findById(conversationId))
                    .willReturn(Optional.of(conversation));
            given(conversation.isParticipant(userA)).willReturn(false);

            // Act + Assert
            assertThatThrownBy(() -> sut.addMessageToConversation(validContent, userA, conversationId))
                    .isInstanceOf(ForbiddenException.class);
            verify(messageRepository, never()).save(any());
        }

        @Test
        void shouldThrowWhenConversationNotFound() {
            // Arrange
            given(conversationRepository.findById(conversationId)).willReturn(Optional.empty());

            // Act + Assert
            assertThatThrownBy(() -> sut.addMessageToConversation(validContent, userA, conversationId))
                    .isInstanceOf(NotFoundException.class);

            verify(messageRepository, never()).save(any());
        }
    }



}