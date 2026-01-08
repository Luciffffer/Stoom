package be.kdg.ipj3.platform.backend.communication.chat.application;

import be.kdg.ipj3.platform.backend.common.domain.DomainEventPublisher;
import be.kdg.ipj3.platform.backend.common.domain.exception.ForbiddenException;
import be.kdg.ipj3.platform.backend.common.domain.exception.NotFoundException;
import be.kdg.ipj3.platform.backend.common.infrastructure.files.PublicFileManager;
import be.kdg.ipj3.platform.backend.communication.chat.application.dtos.ConversationDto;
import be.kdg.ipj3.platform.backend.communication.chat.domain.conversation.Conversation;
import be.kdg.ipj3.platform.backend.communication.chat.domain.conversation.ConversationType;
import be.kdg.ipj3.platform.backend.communication.api.ConversationId;
import be.kdg.ipj3.platform.backend.communication.chat.domain.conversation.ConversationRepository;
import be.kdg.ipj3.platform.backend.game.api.GameApi;
import be.kdg.ipj3.platform.backend.game.api.GameId;
import be.kdg.ipj3.platform.backend.game.api.MultiplayerType;
import be.kdg.ipj3.platform.backend.game.api.dtos.GameDto;
import be.kdg.ipj3.platform.backend.game.api.dtos.GameSpecsDto;
import be.kdg.ipj3.platform.backend.user.api.UserApi;
import be.kdg.ipj3.platform.backend.user.api.UserCosmeticApi;
import be.kdg.ipj3.platform.backend.user.api.UserId;
import be.kdg.ipj3.platform.backend.user.api.dtos.UserDto;
import be.kdg.ipj3.platform.backend.user.profile.api.web.dtos.ProfileDto;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ConversationServiceTest {
    @Mock private ConversationRepository conversationRepository;
    @Mock private UserApi userApi;
    @Mock private PublicFileManager publicFileManager;
    @Mock private GameApi gameApi;
    @Mock private DomainEventPublisher domainEventPublisher;

    private ConversationService sut;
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

        // Initialize the service with all required dependencies
        sut = new ConversationService(
                conversationRepository,
                userApi,
                publicFileManager,
                gameApi,
                null,
                domainEventPublisher
        );

        mockUser(userA);
        mockUser(userB);
        mockUser(userC);
    }

    private void mockUser(UserId userId) {
        UserDto user = mock(UserDto.class);
        lenient().when(user.id()).thenReturn(userId.id());
        lenient().when(user.username()).thenReturn("user-" + userId.id());
        var profileMock = mock(ProfileDto.class);
        lenient().when(user.profile()).thenReturn(profileMock);
        lenient().when(profileMock.avatarUrl()).thenReturn("avatar.png");
        lenient().when(userApi.getUserById(userId.id())).thenReturn(user);
        lenient().when(publicFileManager.getPublicUrl(any())).thenReturn("public-url");
    }

    private GameDto createDummyGameDto(GameId gameId, MultiplayerType type) {
        return new GameDto(
                gameId.value(),
                1,
                new GameSpecsDto("Title", "Desc", "Pub", java.util.List.of("Cat"), 2, "cover", "banner", java.util.List.of(), java.math.BigDecimal.ZERO),
                java.util.List.of(),
                java.util.List.of(),
                true,
                type,
                java.time.LocalDateTime.now(),
                "mount",
                false,
                false,
                false
        );
    }

    @Nested
    class GetConversationByIdTests {
        @Test
        void shouldReturnConversationWhenUserIsParticipant() {
            // Arrange
            Conversation conversation = mockConversation(List.of(userA));
            given(conversationRepository.findById(conversationId))
                    .willReturn(Optional.of(conversation));
            given(conversation.isParticipant(userA)).willReturn(true);

            // Act
            ConversationDto result =
                    sut.getConversationById(userA, conversationId);

            // Assert
            assertThat(result).isNotNull();
            assertThat(result.participants()).hasSize(1);
        }

        @Test
        void shouldThrowForbiddenWhenUserNotParticipant() {
            // Arrange
            Conversation conversation = mockConversation(List.of(userB));
            given(conversationRepository.findById(conversationId))
                    .willReturn(Optional.of(conversation));
            given(conversation.isParticipant(userA)).willReturn(false);

            // Act + Assert
            assertThatThrownBy(() ->
                    sut.getConversationById(userA, conversationId)
            ).isInstanceOf(ForbiddenException.class);
        }

        @Test
        void shouldThrowWhenConversationNotFound() {
            // Arrange
            given(conversationRepository.findById(conversationId))
                    .willReturn(Optional.empty());

            // Act + Assert
            assertThatThrownBy(() ->
                    sut.getConversationById(userA, conversationId)
            ).isInstanceOf(NotFoundException.class);
        }
    }

    @Nested
    class GetConversationsOfUserTests {
        @Test
        void shouldReturnListOfConversations() {
            // Arrange
            Conversation conversation = mockConversation(List.of(userA));
            given(conversationRepository.findAllOfUser(userA))
                    .willReturn(List.of(conversation));

            // Act
            List<ConversationDto> result =
                    sut.getConversationsOfUser(userA);

            // Assert
            assertThat(result).hasSize(1);
        }

        @Test
        void shouldReturnEmptyListWhenNoConversations() {
            // Arrange
            given(conversationRepository.findAllOfUser(userA))
                    .willReturn(List.of());

            // Act
            List<ConversationDto> result =
                    sut.getConversationsOfUser(userA);

            // Assert
            assertThat(result).isEmpty();
        }
    }

    @Nested
    class CreateConversationTests {
        @Test
        void shouldCreateDirectConversationWhenNotExists() {
            // Arrange
            given(conversationRepository.findDirectBetween(userA, userB))
                    .willReturn(Optional.empty());

            // Act
            ConversationDto conversation =
                    sut.create(ConversationType.DIRECT, List.of(userA, userB), null);

            // Assert
            assertThat(conversation).isNotNull();
            verify(conversationRepository).save(any());
        }

        @Test
        void shouldIgnoreGameIdWhenDirectConversation() {
            // Arrange
            GameId gameId = new GameId("test");
            given(conversationRepository.findDirectBetween(userA, userB))
                    .willReturn(Optional.empty());

            // Act
            ConversationDto conversation =
                    sut.create(ConversationType.DIRECT, List.of(userA, userB), gameId);

            // Assert
            assertThat(conversation).isNotNull();
            assertThat(conversation.gameId()).isNull();
            verify(conversationRepository).save(any());
        }

        @Test
        void shouldReturnExistingDirectConversationIfExists() {
            // Arrange
            Conversation existing = mockConversation(List.of(userA, userB));
            given(conversationRepository.findDirectBetween(userA, userB))
                    .willReturn(Optional.of(existing));

            // Act
            ConversationDto result =
                    sut.create(ConversationType.DIRECT, List.of(userA, userB), null);

            // Assert
            assertThat(result).isNotNull();
            verify(conversationRepository, never()).save(any());
        }

        @Test
        void shouldThrowWhenDirectConversationHasNotTwoParticipants() {
            // Act + Assert
            assertThatThrownBy(() ->
                    sut.create(ConversationType.DIRECT, List.of(userA), null)
            ).isInstanceOf(IllegalArgumentException.class);
        }

        @Test
        void shouldCreateGroupConversation() {
            // Arrange
            List<UserId> participants = List.of(userA, userB, userC);

            // Act
            ConversationDto groupConversation =
                    sut.create(ConversationType.GROUP, participants, null);

            // Assert
            assertThat(groupConversation).isNotNull();
            verify(conversationRepository).save(any());
        }

        @Test
        void shouldThrowWhenGroupHasLessThanOneParticipants() {
            // Act + Assert
            assertThatThrownBy(() ->
                    sut.create(ConversationType.GROUP, List.of(), null)
            ).isInstanceOf(IllegalArgumentException.class);
        }
    }

    @Nested
    class RemoveParticipantTests {
        @Test
        void shouldRemoveParticipantAndPublishEvents() {
            // Arrange
            Conversation conversation = mockConversation(List.of(userA, userB));
            given(conversationRepository.findById(conversationId)).willReturn(Optional.of(conversation));

            // Act
            sut.removeParticipant(conversationId, userA);

            // Assert
            verify(conversation).removeParticipant(userA);
            verify(domainEventPublisher).publishEvents(conversation);
            verify(conversationRepository).save(conversation);
        }

        @Test
        void shouldThrowWhenConversationNotFound() {
            // Arrange
            given(conversationRepository.findById(conversationId)).willReturn(Optional.empty());

            // Act + Assert
            assertThatThrownBy(() ->
                    sut.removeParticipant(conversationId, userA)
            ).isInstanceOf(NotFoundException.class);
        }
    }

    @Nested
    class CreateAIBotConversationTests {
        @Test
        void shouldCreateAIBotConversationWhenNotExists() {
            // Arrange
            given(conversationRepository.findAiBotFor(userA)).willReturn(Optional.empty());

            // Act
            ConversationDto dto = sut.create(ConversationType.AIBOT, List.of(userA), null);

            // Assert
            assertThat(dto).isNotNull();
            verify(conversationRepository).save(any());
        }

        @Test
        void shouldReturnExistingAIBotConversationIfExists() {
            // Arrange
            Conversation existing = mockConversation(List.of(userA));
            given(conversationRepository.findAiBotFor(userA)).willReturn(Optional.of(existing));

            // Act
            ConversationDto dto = sut.create(ConversationType.AIBOT, List.of(userA), null);

            // Assert
            assertThat(dto).isNotNull();
            verify(conversationRepository, never()).save(any());
        }

        @Test
        void shouldThrowWhenAIBotConversationHasNotOneParticipant() {
            // Act + Assert
            assertThatThrownBy(() ->
                    sut.create(ConversationType.AIBOT, List.of(userA, userB), null)
            ).isInstanceOf(IllegalArgumentException.class);
        }
    }

    private Conversation mockConversation(List<UserId> participants) {
        return mockConversation(participants, null);
    }

    private Conversation mockConversation(List<UserId> participants, GameId gameId) {
        Conversation conversation = mock(Conversation.class);
        lenient().when(conversation.getId()).thenReturn(conversationId);
        lenient().when(conversation.getParticipants()).thenReturn(participants);
        lenient().when(conversation.getType()).thenReturn(ConversationType.GROUP);
        lenient().when(conversation.getCreated()).thenReturn(LocalDateTime.now());
        lenient().when(conversation.getGameId()).thenReturn(gameId);

        if (gameId != null) {
            lenient().when(gameApi.getGameById(gameId))
                    .thenReturn(createDummyGameDto(gameId, MultiplayerType.ONLINE));
        }

        return conversation;
    }
}