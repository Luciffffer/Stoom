package be.kdg.ipj3.platform.backend.lobby.lobby.application;

import be.kdg.ipj3.platform.backend.common.domain.DomainEventPublisher;
import be.kdg.ipj3.platform.backend.common.domain.exception.NotFoundException;
import be.kdg.ipj3.platform.backend.game.api.GameApi;
import be.kdg.ipj3.platform.backend.game.api.GameId;
import be.kdg.ipj3.platform.backend.game.api.MultiplayerType;
import be.kdg.ipj3.platform.backend.game.api.dtos.GameDto;
import be.kdg.ipj3.platform.backend.game.api.dtos.GameSpecsDto;
import be.kdg.ipj3.platform.backend.lobby.lobby.domain.lobby.Lobby;
import be.kdg.ipj3.platform.backend.lobby.lobby.domain.lobby.LobbyRepository;
import be.kdg.ipj3.platform.backend.lobby.lobby.domain.lobby.LobbyStatus;
import be.kdg.ipj3.platform.backend.lobby.lobby.domain.lobby.LobbyType;
import be.kdg.ipj3.platform.backend.lobby.lobby.domain.lobby.player.HumanPlayer;
import be.kdg.ipj3.platform.backend.lobby.lobby.domain.lobby.player.PlayerId;
import be.kdg.ipj3.platform.backend.lobby.lobby.domain.lobby.playerprojection.PlayerProjectionRepository;
import be.kdg.ipj3.platform.backend.user.api.FriendApi;
import be.kdg.ipj3.platform.backend.user.api.UserApi;
import be.kdg.ipj3.platform.backend.user.api.UserId;
import be.kdg.ipj3.platform.backend.user.api.dtos.UserDto;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class LobbyServiceTest {

    @Mock
    private LobbyRepository lobbyRepository;

    @Mock
    private GameApi gameApi;

    @Mock
    private DomainEventPublisher domainEventPublisher;

    @Mock
    private PlayerProjectionRepository playerProjectionRepository;

    @Mock
    private FriendApi friendApi;

    @Mock
    private UserApi userApi;

    @InjectMocks
    private LobbyService sut;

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

    @Test
    void shouldCreatePublicLobbyIfUserHasNoLobby() {
        var gameId = new GameId("g1");
        var host = new PlayerId(UUID.randomUUID());

        when(gameApi.getGameById(gameId)).thenReturn(createDummyGameDto(gameId, MultiplayerType.ONLINE));
        when(lobbyRepository.findActiveLobbyByHumanPlayersIdAndGameId(host, gameId))
                .thenReturn(Optional.empty());

        Lobby createdLobby = sut.createLobby(gameId, LobbyType.PUBLIC, host).lobby();

        assertThat(createdLobby).isNotNull();
        assertThat(createdLobby.getType()).isEqualTo(LobbyType.PUBLIC);
        assertThat(createdLobby.getHumanPlayers())
                .extracting(HumanPlayer::getPlayerId)
                .containsExactly(host);

        verify(gameApi).getGameById(gameId);
        verify(lobbyRepository).findActiveLobbyByHumanPlayersIdAndGameId(host, gameId);
        verify(lobbyRepository).save(any(Lobby.class));
    }

    @Test
    void shouldCreatePrivateLobbyWithInviteCode() {
        var gameId = new GameId("g1");
        var host = new PlayerId(UUID.randomUUID());

        Lobby privateLobby = Lobby.create(gameId, LobbyType.PRIVATE, 2, host, MultiplayerType.ONLINE);

        assertThat(privateLobby).isNotNull();
        assertThat(privateLobby.getType()).isEqualTo(LobbyType.PRIVATE);
        assertThat(privateLobby.getInviteCode()).isNotNull();
        assertThat(privateLobby.getHumanPlayers())
                .extracting(HumanPlayer::getPlayerId)
                .containsExactly(host);
    }

    @Test
    void shouldCreateAiLobbySuccessfully() {
        var gameId = new GameId("g1");
        var host = new PlayerId(UUID.randomUUID());

        Lobby aiLobby = Lobby.create(gameId, LobbyType.AI, 2, host, MultiplayerType.ONLINE);

        assertThat(aiLobby).isNotNull();
        assertThat(aiLobby.getType()).isEqualTo(LobbyType.AI);
        assertThat(aiLobby.getHumanPlayers())
                .extracting(HumanPlayer::getPlayerId)
                .containsExactly(host);
    }

    @Test
    void shouldThrowIfPlayerAlreadyInLobby() {
        var gameId = new GameId("g1");
        var host = new PlayerId(UUID.randomUUID());
        var existingLobby = Lobby.create(gameId, LobbyType.PUBLIC, 2, host, MultiplayerType.ONLINE);

        when(gameApi.getGameById(gameId)).thenReturn(createDummyGameDto(gameId, MultiplayerType.ONLINE));
        when(lobbyRepository.findActiveLobbyByHumanPlayersIdAndGameId(host, gameId))
                .thenReturn(Optional.of(existingLobby));

        assertThatThrownBy(() -> sut.createLobby(gameId, LobbyType.PUBLIC, host))
                .isInstanceOf(IllegalStateException.class)
                .hasMessage("Player is already in a lobby");

        verify(gameApi).getGameById(gameId);
        verify(lobbyRepository).findActiveLobbyByHumanPlayersIdAndGameId(host, gameId);
    }

    @Test
    void shouldThrowWhenAddingPlayerToAiLobby() {
        var gameId = new GameId("g1");
        var host = new PlayerId(UUID.randomUUID());
        var newPlayer = new PlayerId(UUID.randomUUID());

        Lobby aiLobby = Lobby.create(gameId, LobbyType.AI, 2, host, MultiplayerType.ONLINE);

        assertThatThrownBy(() -> aiLobby.addPlayer(newPlayer))
                .isInstanceOf(IllegalStateException.class)
                .hasMessage("Cannot add players to an AI lobby");

        assertThat(aiLobby.getHumanPlayers())
                .extracting(HumanPlayer::getPlayerId)
                .containsExactly(host);
    }

    @Test
    void shouldThrowWhenAddingPlayerToFullLobby() {
        var gameId = new GameId("g1");
        var host = new PlayerId(UUID.randomUUID());
        var extraPlayer = new PlayerId(UUID.randomUUID());

        Lobby lobby = Lobby.create(gameId, LobbyType.PUBLIC, 1, host, MultiplayerType.ONLINE);

        assertThatThrownBy(() -> lobby.addPlayer(extraPlayer))
                .isInstanceOf(IllegalStateException.class)
                .hasMessage("Lobby is full");

        assertThat(lobby.getHumanPlayers())
                .extracting(HumanPlayer::getPlayerId)
                .containsExactly(host);
    }

    @Test
    void shouldReturnLobbyWhenPlayerExistsInLobby() {
        // Arrange
        var playerId = new PlayerId(UUID.randomUUID());
        var gameId = new GameId("game-1");
        var lobby = Lobby.create(gameId, LobbyType.PUBLIC, 2, playerId, MultiplayerType.ONLINE);

        when(lobbyRepository.findActiveLobbyByHumanPlayersIdAndGameId(playerId, gameId))
                .thenReturn(Optional.of(lobby));

        // Act
        Lobby fetchedLobby = sut.getActiveLobbyWithPlayerProjections(playerId, gameId).lobby();

        // Assert
        assertThat(fetchedLobby).isNotNull();
        assertTrue(fetchedLobby.getHumanPlayers().stream().anyMatch(p -> p.getPlayerId().equals(playerId)));
        assertThat(fetchedLobby.getType()).isEqualTo(LobbyType.PUBLIC);
    }

    @Test
    void shouldThrowNotFoundWhenPlayerHasNoLobby() {
        // Arrange
        var playerId = new PlayerId(UUID.randomUUID());
        var gameId = new GameId("game-1");

        when(lobbyRepository.findActiveLobbyByHumanPlayersIdAndGameId(playerId, gameId))
                .thenReturn(Optional.empty());

        // Act & Assert
        assertThatThrownBy(() -> sut.getActiveLobbyWithPlayerProjections(playerId, gameId))
                .isInstanceOf(NotFoundException.class)
                .hasMessage("Player is not in an active lobby for the specified game");
    }

    @Test
    void shouldRemovePlayerFromActiveLobbyWhenOthersRemain() {
        // Arrange
        var host = new PlayerId(UUID.randomUUID());
        var otherPlayer = new PlayerId(UUID.randomUUID());
        var gameId = new GameId("game-1");
        var lobby = Lobby.create(gameId, LobbyType.PUBLIC, 2, host, MultiplayerType.ONLINE);
        lobby.addPlayer(otherPlayer);

        when(lobbyRepository.findActiveLobbyByHumanPlayersIdAndGameId(host, gameId)).thenReturn(java.util.Optional.of(lobby));

        // Act
        sut.leaveActiveLobby(host, gameId);

        // Assert
        assertThat(lobby.getHumanPlayers())
                .extracting(HumanPlayer::getPlayerId)
                .containsExactly(otherPlayer);
        verify(lobbyRepository).save(lobby);
        verify(lobbyRepository, never()).delete(any());
    }

    @Test
    void shouldDeleteLobbyWhenLastPlayerLeaves() {
        // Arrange
        var host = new PlayerId(UUID.randomUUID());
        var gameId = new GameId("game-1");
        var lobby = Lobby.create(gameId, LobbyType.PUBLIC, 2, host, MultiplayerType.ONLINE);

        when(lobbyRepository.findActiveLobbyByHumanPlayersIdAndGameId(host, gameId)).thenReturn(java.util.Optional.of(lobby));

        // Act
        sut.leaveActiveLobby(host, gameId);

        // Assert
        assertThat(lobby.getHumanPlayers()).isEmpty();
        verify(lobbyRepository).delete(lobby);
        verify(lobbyRepository, never()).save(lobby);
    }

    @Test
    void shouldThrowIfPlayerNotInAnyLobby() {
        // Arrange
        var player = new PlayerId(UUID.randomUUID());
        var gameId = new GameId("game-1");
        when(lobbyRepository.findActiveLobbyByHumanPlayersIdAndGameId(player, gameId)).thenReturn(java.util.Optional.empty());

        // Act & Assert
        assertThatThrownBy(() -> sut.leaveActiveLobby(player, gameId))
                .isInstanceOf(NotFoundException.class)
                .hasMessage("Player is not in an active lobby for the specified game");
    }

    @Test
    void shouldThrowIfLobbyAlreadyStarted() {
        // Arrange
        var host = new PlayerId(UUID.randomUUID());
        var gameId = new GameId("game-1");
        var lobby = Lobby.create(gameId, LobbyType.PUBLIC, 2, host, MultiplayerType.ONLINE);

        // Start the game
        lobby.addPlayer(new PlayerId(UUID.randomUUID())); // fill lobby
        lobby.requestStart(host);

        when(lobbyRepository.findActiveLobbyByHumanPlayersIdAndGameId(host, gameId)).thenReturn(java.util.Optional.of(lobby));

        // Act & Assert
        assertThatThrownBy(() -> sut.leaveActiveLobby(host, gameId))
                .isInstanceOf(IllegalStateException.class)
                .hasMessage("Cannot leave a lobby that has already started");
    }

    @Test
    void shouldCreatePrivateLobbyIfUserHasNoLobby() {
        var gameId = new GameId("g1");
        var host = new PlayerId(UUID.randomUUID());

        when(gameApi.getGameById(gameId)).thenReturn(createDummyGameDto(gameId, MultiplayerType.ONLINE));
        when(lobbyRepository.findActiveLobbyByHumanPlayersIdAndGameId(host, gameId))
                .thenReturn(Optional.empty());

        Lobby createdLobby = sut.createLobby(gameId, LobbyType.PRIVATE, host).lobby();

        assertThat(createdLobby).isNotNull();
        assertThat(createdLobby.getType()).isEqualTo(LobbyType.PRIVATE);
        assertThat(createdLobby.getHumanPlayers())
                .extracting(HumanPlayer::getPlayerId)
                .containsExactly(host);

        assertThat(createdLobby.getInviteCode()).isNotNull();

        verify(gameApi).getGameById(gameId);
        verify(lobbyRepository).findActiveLobbyByHumanPlayersIdAndGameId(host, gameId);
        verify(lobbyRepository).save(any(Lobby.class));
    }

    @Test
    void shouldNotCreatePrivateLobbyIfPlayerAlreadyInLobby() {
        // Arrange
        var gameId = new GameId("g1");
        var host = new PlayerId(UUID.randomUUID());
        var existingLobby = Lobby.create(gameId, LobbyType.PUBLIC, 2, host, MultiplayerType.ONLINE);

        when(gameApi.getGameById(gameId)).thenReturn(createDummyGameDto(gameId, MultiplayerType.ONLINE));
        when(lobbyRepository.findActiveLobbyByHumanPlayersIdAndGameId(host, gameId))
                .thenReturn(Optional.of(existingLobby));

        // Act & Assert
        assertThatThrownBy(() -> sut.createLobby(gameId, LobbyType.PRIVATE, host))
                .isInstanceOf(IllegalStateException.class)
                .hasMessage("Player is already in a lobby");

        verify(gameApi).getGameById(gameId);
        verify(lobbyRepository).findActiveLobbyByHumanPlayersIdAndGameId(host, gameId);
        verify(lobbyRepository, never()).save(any());
    }

    @Test
    void shouldThrowIfCreatingNonPrivateLobbyForLocalGame() {
        var host = new PlayerId(UUID.randomUUID());
        var gameId = new GameId("local-game");

        when(gameApi.getGameById(gameId)).thenReturn(createDummyGameDto(gameId, MultiplayerType.LOCAL));
        when(lobbyRepository.findActiveLobbyByHumanPlayersIdAndGameId(host, gameId))
                .thenReturn(Optional.empty());

        assertThatThrownBy(() -> sut.createLobby(gameId, LobbyType.PUBLIC, host))
                .isInstanceOf(IllegalStateException.class)
                .hasMessage("Local games can only have private lobbies");

        verify(gameApi).getGameById(gameId);
        verify(lobbyRepository).findActiveLobbyByHumanPlayersIdAndGameId(host, gameId);
        verify(lobbyRepository, never()).save(any());
    }

    @Test
    void shouldCreatePrivateLobbyForLocalGame() {
        var host = new PlayerId(UUID.randomUUID());
        var gameId = new GameId("local-game");

        when(gameApi.getGameById(gameId)).thenReturn(createDummyGameDto(gameId, MultiplayerType.LOCAL));
        when(lobbyRepository.findActiveLobbyByHumanPlayersIdAndGameId(host, gameId))
                .thenReturn(Optional.empty());

        Lobby createdLobby = sut.createLobby(gameId, LobbyType.PRIVATE, host).lobby();

        assertThat(createdLobby).isNotNull();
        assertThat(createdLobby.getType()).isEqualTo(LobbyType.PRIVATE);
        verify(gameApi).getGameById(gameId);
        verify(lobbyRepository).save(any(Lobby.class));
    }

    @Test
    void shouldJoinPrivateLobbyWithInviteCode() {
        // Arrange
        var player = new PlayerId(UUID.randomUUID());
        var host = new PlayerId(UUID.randomUUID());
        var gameId = new GameId("g1");

        Lobby lobby = Lobby.create(gameId, LobbyType.PRIVATE, 2, host, MultiplayerType.ONLINE);

        when(lobbyRepository.findLobbyByInviteCode("ABCD1234"))
                .thenReturn(Optional.of(lobby));

        when(lobbyRepository.findLobbyByPlayerId(player))
                .thenReturn(Optional.empty());

        // Act
        Lobby result = sut.addPlayerByInviteCode("ABCD1234", player).lobby();

        // Assert
        assertThat(result).isNotNull();
        assertThat(result.getHumanPlayers())
                .extracting(HumanPlayer::getPlayerId)
                .containsExactlyInAnyOrder(host, player);
        verify(lobbyRepository).save(lobby);
    }

    @Test
    void shouldFailToJoinFullLobbyWithInviteCode() {
        // Arrange
        var host = new PlayerId(UUID.randomUUID());
        var player = new PlayerId(UUID.randomUUID());
        var gameId = new GameId("g1");

        Lobby fullLobby = Lobby.create(gameId, LobbyType.PRIVATE, 2, host, MultiplayerType.ONLINE);
        fullLobby.addPlayer(new PlayerId(UUID.randomUUID())); // lobby now at max capacity

        when(lobbyRepository.findLobbyByInviteCode("WXYZ5678"))
                .thenReturn(Optional.of(fullLobby));

        when(lobbyRepository.findLobbyByPlayerId(player))
                .thenReturn(Optional.empty());

        // Act & Assert
        assertThatThrownBy(() -> sut.addPlayerByInviteCode("WXYZ5678", player))
                .isInstanceOf(IllegalStateException.class)
                .hasMessage("Lobby is full");

        verify(lobbyRepository, never()).save(fullLobby);
    }

    @Test
    void shouldFailToJoinLobbyThatDoesNotExist() {
        // Arrange
        var player = new PlayerId(UUID.randomUUID());

        when(lobbyRepository.findLobbyByInviteCode("INVALIDCODE"))
                .thenReturn(Optional.empty());

        // Act & Assert
        assertThatThrownBy(() -> sut.addPlayerByInviteCode("INVALIDCODE", player))
                .isInstanceOf(NotFoundException.class)
                .hasMessage("No lobby found with the provided invite code");
    }

    @Test
    void shouldFailToJoinLobbyWhenAlreadyInLobby() {
        // Arrange
        var host = new PlayerId(UUID.randomUUID());
        var player = new PlayerId(UUID.randomUUID());
        var gameId = new GameId("g1");

        Lobby existingLobby = Lobby.create(gameId, LobbyType.PUBLIC, 2, player, MultiplayerType.ONLINE);
        Lobby privateLobby = Lobby.create(gameId, LobbyType.PRIVATE, 2, host, MultiplayerType.ONLINE);

        when(lobbyRepository.findLobbyByInviteCode("ABCD1234"))
                .thenReturn(Optional.of(privateLobby));

        when(lobbyRepository.findLobbyByPlayerId(player))
                .thenReturn(Optional.of(existingLobby));

        // Act & Assert
        assertThatThrownBy(() -> sut.addPlayerByInviteCode("ABCD1234", player))
                .isInstanceOf(IllegalStateException.class)
                .hasMessage("Player is already in a lobby");

        verify(lobbyRepository, never()).save(any());
    }

    @Test
    void shouldFailToJoinLobbyThatHasAlreadyStarted() {
        // Arrange
        var host = new PlayerId(UUID.randomUUID());
        var player = new PlayerId(UUID.randomUUID());
        var lobby = Lobby.create(new GameId("game-1"), LobbyType.PRIVATE, 2, host, MultiplayerType.ONLINE);

        lobby.addPlayer(new PlayerId(UUID.randomUUID()));
        lobby.requestStart(host);

        when(lobbyRepository.findLobbyByInviteCode("ABCD1234"))
                .thenReturn(Optional.of(lobby));

        when(lobbyRepository.findLobbyByPlayerId(player))
                .thenReturn(Optional.empty());

        // Act & Assert
        assertThatThrownBy(() -> sut.addPlayerByInviteCode("ABCD1234", player))
                .isInstanceOf(IllegalStateException.class)
                .hasMessage("Cannot join a lobby that has already started");

        verify(lobbyRepository, never()).save(any());
    }

    // ===== AI Player Tests =====

    @Test
    void shouldAddAiPlayerWithValidAiTypeId() {
        // Arrange
        var host = new PlayerId(UUID.randomUUID());
        var gameId = new GameId("tictactoe");
        var lobby = Lobby.create(gameId, LobbyType.AI, 2, host, MultiplayerType.ONLINE);

        when(lobbyRepository.findActiveLobbyByHumanPlayersIdAndGameId(host, gameId)).thenReturn(Optional.of(lobby));
        when(gameApi.isValidAiTypeId("tictactoe", "easy")).thenReturn(true);

        // Act
        LobbyWithPlayerProjectionData result = sut.addAiPlayer(host, gameId, "easy");

        // Assert
        assertThat(result.lobby().getAiPlayers()).hasSize(1);
        assertThat(result.lobby().getAiPlayers().getFirst().aiTypeId()).isEqualTo("easy");
        verify(lobbyRepository).save(lobby);
        verify(gameApi).isValidAiTypeId("tictactoe", "easy");
    }

    @Test
    void shouldRejectInvalidAiTypeId() {
        // Arrange
        var host = new PlayerId(UUID.randomUUID());
        var gameId = new GameId("tictactoe");
        var lobby = Lobby.create(gameId, LobbyType.AI, 2, host, MultiplayerType.ONLINE);

        when(lobbyRepository.findActiveLobbyByHumanPlayersIdAndGameId(host, gameId)).thenReturn(Optional.of(lobby));
        when(gameApi.isValidAiTypeId("tictactoe", "invalid_bot")).thenReturn(false);

        // Act & Assert
        assertThatThrownBy(() -> sut.addAiPlayer(host, gameId, "invalid_bot"))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("AI type 'invalid_bot' is not supported");

        verify(lobbyRepository, never()).save(any());
    }

    @Test
    void shouldStartGameAutomaticallyWhenAllPlayersReady() {
        // Arrange
        var player1 = new PlayerId(UUID.randomUUID());
        var player2 = new PlayerId(UUID.randomUUID());
        var gameId = new GameId("game-1");
        var lobby = Lobby.create(gameId, LobbyType.PUBLIC, 2, player1, MultiplayerType.ONLINE);
        lobby.addPlayer(player2);

        when(lobbyRepository.findActiveLobbyByHumanPlayersIdAndGameId(player1, gameId))
                .thenReturn(Optional.of(lobby));
        when(lobbyRepository.findActiveLobbyByHumanPlayersIdAndGameId(player2, gameId))
                .thenReturn(Optional.of(lobby));

        // Act
        sut.updatePlayerReadyStatus(player1, gameId, true);
        sut.updatePlayerReadyStatus(player2, gameId, true);

        // Assert
        assertThat(lobby.getHumanPlayers())
                .allMatch(HumanPlayer::getIsReady);
        assertThat(lobby.getStatus()).isEqualTo(LobbyStatus.START_REQUESTED);
        verify(lobbyRepository, times(2)).save(lobby);
    }

    @Test
    void shouldThrowWhenPlayerNotInLobbyTriesToReady() {
        // Arrange
        var player = new PlayerId(UUID.randomUUID());
        var gameId = new GameId("game-1");

        when(lobbyRepository.findActiveLobbyByHumanPlayersIdAndGameId(player, gameId))
                .thenReturn(Optional.empty());

        // Act & Assert
        assertThatThrownBy(() -> sut.updatePlayerReadyStatus(player, gameId, true))
                .isInstanceOf(NotFoundException.class)
                .hasMessage("Player is not in an active lobby for the specified game");

        verify(lobbyRepository, never()).save(any());
    }

    @Test
    void shouldThrowWhenPlayerTriesToReadyAfterGameStartRequested() {
        // Arrange
        var player1 = new PlayerId(UUID.randomUUID());
        var player2 = new PlayerId(UUID.randomUUID());
        var gameId = new GameId("game-1");
        var lobby = Lobby.create(gameId, LobbyType.PUBLIC, 2, player1, MultiplayerType.ONLINE);
        lobby.addPlayer(player2);
        lobby.updatePlayerReadyStatus(player1, true);
        lobby.updatePlayerReadyStatus(player2, true); // This triggers game start

        when(lobbyRepository.findActiveLobbyByHumanPlayersIdAndGameId(player1, gameId))
                .thenReturn(Optional.of(lobby));

        // Act & Assert
        assertThatThrownBy(() -> sut.updatePlayerReadyStatus(player1, gameId, true))
                .isInstanceOf(IllegalStateException.class)
                .hasMessage("Cannot change ready status when game start has been requested");

        assertThat(lobby.getHumanPlayers().stream()
                .filter(p -> p.getPlayerId().equals(player1))
                .findFirst()
                .get()
                .getIsReady())
                .isTrue();

        verify(lobbyRepository, never()).save(any());
    }

    @Test
    void shouldThrowWhenPlayerTriesToUnreadyAfterGameStartRequested() {
        // Arrange
        var player1 = new PlayerId(UUID.randomUUID());
        var player2 = new PlayerId(UUID.randomUUID());
        var gameId = new GameId("game-1");
        var lobby = Lobby.create(gameId, LobbyType.PUBLIC, 2, player1, MultiplayerType.ONLINE);
        lobby.addPlayer(player2);
        lobby.updatePlayerReadyStatus(player1, true);
        lobby.updatePlayerReadyStatus(player2, true); // This triggers game start

        when(lobbyRepository.findActiveLobbyByHumanPlayersIdAndGameId(player1, gameId))
                .thenReturn(Optional.of(lobby));

        // Act & Assert
        assertThatThrownBy(() -> sut.updatePlayerReadyStatus(player1, gameId, false))
                .isInstanceOf(IllegalStateException.class)
                .hasMessage("Cannot change ready status when game start has been requested");

        assertThat(lobby.getHumanPlayers().stream()
                .filter(p -> p.getPlayerId().equals(player1))
                .findFirst()
                .get()
                .getIsReady())
                .isTrue();

        verify(lobbyRepository, never()).save(any());
    }

    @Test
    void shouldThrowWhenPlayerTriesToUnreadyWhileAlreadyNotReady() {
        // Arrange
        var player1 = new PlayerId(UUID.randomUUID());
        var player2 = new PlayerId(UUID.randomUUID());
        var gameId = new GameId("game-1");
        var lobby = Lobby.create(gameId, LobbyType.PUBLIC, 2, player1, MultiplayerType.ONLINE);
        lobby.addPlayer(player2);
        // player1 is already not ready by default

        when(lobbyRepository.findActiveLobbyByHumanPlayersIdAndGameId(player1, gameId))
                .thenReturn(Optional.of(lobby));

        // Act & Assert
        assertThatThrownBy(() -> sut.updatePlayerReadyStatus(player1, gameId, false))
                .isInstanceOf(IllegalStateException.class)
                .hasMessage("Player is already not ready");

        verify(lobbyRepository, never()).save(any());
    }

    @Test
    void shouldNotStartGameWhenNotAllPlayersAreReady() {
        // Arrange
        var player1 = new PlayerId(UUID.randomUUID());
        var player2 = new PlayerId(UUID.randomUUID());
        var gameId = new GameId("game-1");
        var lobby = Lobby.create(gameId, LobbyType.PUBLIC, 2, player1, MultiplayerType.ONLINE);
        lobby.addPlayer(player2);

        when(lobbyRepository.findActiveLobbyByHumanPlayersIdAndGameId(player1, gameId))
                .thenReturn(Optional.of(lobby));

        // Act
        sut.updatePlayerReadyStatus(player1, gameId, true);

        // Assert
        assertThat(lobby.getStatus()).isEqualTo(LobbyStatus.PREGAME);
        assertThat(lobby.getHumanPlayers().stream()
                .filter(p -> p.getPlayerId().equals(player2))
                .findFirst()
                .get()
                .getIsReady())
                .isFalse();
        verify(lobbyRepository).save(lobby);
    }

    // ===== Invitation Tests =====

    @Test
    void shouldSendInvitationToFriend() {
        // Arrange
        var hostId = new PlayerId(UUID.randomUUID());
        var friendId = new UserId(UUID.randomUUID());
        var gameId = new GameId("tictactoe");
        var lobby = Lobby.create(gameId, LobbyType.PRIVATE, 2, hostId, MultiplayerType.ONLINE);

        when(lobbyRepository.findActiveLobbyByHumanPlayersIdAndGameId(hostId, gameId))
                .thenReturn(Optional.of(lobby));
        when(friendApi.areFriends(new UserId(hostId.id()), friendId))
                .thenReturn(true);
        when(userApi.getUserById(hostId.id()))
                .thenReturn(new UserDto(
                        hostId.id(),
                        "host@test.com",
                        "HostUser",
                        "Host",
                        "User",
                        null,
                        0,
                        "frame.png",
                        false,
                        false
                ));

        // Act
        sut.sendInvitation(hostId, gameId, friendId);

        // Assert
        verify(lobbyRepository).save(lobby);
        verify(domainEventPublisher).publishEvents(lobby);
    }

    @Test
    void shouldRejectInvitationToNonFriend() {
        // Arrange
        var hostId = new PlayerId(UUID.randomUUID());
        var nonFriendId = new UserId(UUID.randomUUID());
        var gameId = new GameId("tictactoe");
        var lobby = Lobby.create(gameId, LobbyType.PRIVATE, 2, hostId, MultiplayerType.ONLINE);

        when(lobbyRepository.findActiveLobbyByHumanPlayersIdAndGameId(hostId, gameId))
                .thenReturn(Optional.of(lobby));
        when(friendApi.areFriends(new UserId(hostId.id()),
                nonFriendId))
                .thenReturn(false);

        // Act & Assert
        assertThatThrownBy(() -> sut.sendInvitation(hostId, gameId, nonFriendId))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("You can only invite friends to your lobby");

        verify(lobbyRepository, never()).save(any());
    }

    @Test
    void shouldAllowInvitationFromNonHost() {
        // Arrange
        var hostId = new PlayerId(UUID.randomUUID());
        var nonHostId = new PlayerId(UUID.randomUUID());
        var friendId = new UserId(UUID.randomUUID());
        var gameId = new GameId("tictactoe");
        var lobby = Lobby.create(gameId, LobbyType.PRIVATE, 2, hostId, MultiplayerType.ONLINE);
        lobby.addPlayer(nonHostId);

        when(lobbyRepository.findActiveLobbyByHumanPlayersIdAndGameId(nonHostId, gameId))
                .thenReturn(Optional.of(lobby));
        when(friendApi.areFriends(new UserId(nonHostId.id()),
                friendId))
                .thenReturn(true);
        when(userApi.getUserById(nonHostId.id()))
                .thenReturn(new UserDto(
                        hostId.id(),
                        "host@test.com",
                        "HostUser",
                        "Host",
                        "User",
                        null,
                        0,
                        "frame.png",
                        false,
                        false
                ));

        // Act
        sut.sendInvitation(nonHostId, gameId, friendId);

        // Assert
        verify(lobbyRepository).save(lobby);
        verify(domainEventPublisher).publishEvents(lobby);
    }

    @Test
    void shouldRejectInvitationToPublicLobby() {
        // Arrange
        var hostId = new PlayerId(UUID.randomUUID());
        var friendId = new UserId(UUID.randomUUID());
        var gameId = new GameId("tictactoe");
        var lobby = Lobby.create(gameId, LobbyType.PUBLIC, 2, hostId, MultiplayerType.ONLINE);

        when(lobbyRepository.findActiveLobbyByHumanPlayersIdAndGameId(hostId, gameId))
                .thenReturn(Optional.of(lobby));
        when(friendApi.areFriends(new UserId(hostId.id()),
                friendId))
                .thenReturn(true);
        when(userApi.getUserById(hostId.id()))
                .thenReturn(new UserDto(
                        hostId.id(),
                        "host@test.com",
                        "HostUser",
                        "Host",
                        "User",
                        null,
                        0,
                        "frame.png",
                        false,
                        false
                ));

        // Act & Assert
        assertThatThrownBy(() -> sut.sendInvitation(hostId, gameId, friendId))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("Public lobbies don't require invites");

        verify(lobbyRepository, never()).save(any());
    }
}