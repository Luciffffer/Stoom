package be.kdg.ipj3.platform.backend.communication.chat.application;

import be.kdg.ipj3.platform.backend.common.domain.exception.ForbiddenException;
import be.kdg.ipj3.platform.backend.common.domain.exception.NotFoundException;
import be.kdg.ipj3.platform.backend.communication.chat.domain.conversation.Conversation;
import be.kdg.ipj3.platform.backend.communication.chat.domain.conversation.ConversationType;
import be.kdg.ipj3.platform.backend.communication.internalapi.ConversationId;
import be.kdg.ipj3.platform.backend.communication.chat.domain.conversation.ConversationRepository;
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

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ConversationServiceTest {

    @Mock private ConversationRepository conversationRepository;
    @InjectMocks private ConversationService sut;

    private UserId userA;
    private UserId userB;
    private UserId userC;
    private ConversationId conversationId;

    @BeforeEach
    void setUp() {
        userA = UserId.create();
        userB = UserId.create();
        userC = UserId.create();
        conversationId = ConversationId.create();
    }

    @Nested
    class GetConversationByIdTests {

        @Test
        void shouldReturnConversationWhenUserIsParticipant() {
            // Arrange
            Conversation conversation = mock(Conversation.class);
            given(conversationRepository.findById(conversationId))
                    .willReturn(Optional.of(conversation));
            given(conversation.isParticipant(userA)).willReturn(true);

            // Act
            Conversation result = sut.getConversationById(userA, conversationId);

            // Assert
            assertThat(result).isEqualTo(conversation);
        }

        @Test
        void shouldThrowForbiddenWhenUserNotParticipant() {
            // Arrange
            Conversation conversation = mock(Conversation.class);
            given(conversationRepository.findById(conversationId))
                    .willReturn(Optional.of(conversation));
            given(conversation.isParticipant(userA)).willReturn(false);

            // Act + Assert
            assertThatThrownBy(() -> sut.getConversationById(userA, conversationId))
                    .isInstanceOf(ForbiddenException.class);
        }

        @Test
        void shouldThrowWhenConversationNotFound() {
            // Arrange
            given(conversationRepository.findById(conversationId))
                    .willReturn(Optional.empty());

            // Act + Assert
            assertThatThrownBy(() -> sut.getConversationById(userA, conversationId))
                    .isInstanceOf(NotFoundException.class);
        }
    }

    @Nested
    class GetConversationsOfUserTests {

        @Test
        void shouldReturnListOfConversations() {
            // Arrange
            Conversation conversation = mock(Conversation.class);
            given(conversationRepository.findAllOfUser(userA)).willReturn(List.of(conversation));

            // Act
            List<Conversation> result = sut.getConversationsOfUser(userA);

            // Assert
            assertThat(result).hasSize(1).contains(conversation);
        }

        @Test
        void shouldReturnEmptyListWhenNoConversations() {
            // Arrange
            given(conversationRepository.findAllOfUser(userA)).willReturn(List.of());

            // Act
            List<Conversation> result = sut.getConversationsOfUser(userA);

            // Assert
            assertThat(result).isEmpty();
        }
    }

    @Nested
    class CreateConversationTests {

        @Test
        void shouldCreateDirectConversationWhenNotExists() {
            // Arrange
            given(conversationRepository.findDirectBetween(userA, userB)).willReturn(Optional.empty());

            // Act
            Conversation conversation = sut.create(ConversationType.DIRECT, List.of(userA, userB));

            // Assert
            assertThat(conversation).isNotNull();
            verify(conversationRepository).save(conversation);
        }

        @Test
        void shouldReturnExistingDirectConversationIfExists() {
            // Arrange
            Conversation existing = mock(Conversation.class);
            given(conversationRepository.findDirectBetween(userA, userB))
                    .willReturn(Optional.of(existing));

            // Act
            Conversation result = sut.create(ConversationType.DIRECT, List.of(userA, userB));

            // Assert
            assertThat(result).isEqualTo(existing);
            verify(conversationRepository, never()).save(any());
        }

        @Test
        void shouldThrowWhenDirectConversationHasNotTwoParticipants() {
            // Arrange + Act + Assert
            assertThatThrownBy(() -> sut.create(ConversationType.DIRECT, List.of(userA)))
                    .isInstanceOf(IllegalArgumentException.class);
        }

        @Test
        void shouldCreateGroupConversation() {
            // Arrange
            List<UserId> participants = List.of(userA, userB, userC);

            // Act
            Conversation groupConversation = sut.create(ConversationType.GROUP, participants);

            // Assert
            assertThat(groupConversation).isNotNull();
            verify(conversationRepository).save(groupConversation);
        }

        @Test
        void shouldThrowWhenGroupHasLessThanThreeParticipants() {
            // Arrange + Act + Assert
            assertThatThrownBy(() -> sut.create(ConversationType.GROUP, List.of(userA, userB)))
                    .isInstanceOf(IllegalArgumentException.class);
        }
    }

}
