package be.kdg.ipj3.platform.backend.lobby.lobby.application;

import be.kdg.ipj3.platform.backend.lobby.lobby.domain.*;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class LobbyServiceTest {

    @Mock
    private LobbyRepository lobbyRepository;

    @InjectMocks
    private LobbyService sut;

    @Test
    void shouldCreatePublicLobbyIfUserHasNoLobby() {
        var gameId = new GameId("g1");
        var host = new PlayerId(UUID.randomUUID());

        when(lobbyRepository.findLobbyByPlayerId(host))
                .thenReturn(Optional.empty());

        Lobby createdLobby = sut.createLobby(gameId, LobbyType.PUBLIC, host);

        assertThat(createdLobby).isNotNull();
        assertThat(createdLobby.getType()).isEqualTo(LobbyType.PUBLIC);
        assertThat(createdLobby.getPlayers()).containsExactly(host);

        verify(lobbyRepository).findLobbyByPlayerId(host);
        verify(lobbyRepository).save(any(Lobby.class));
    }

    @Test
    void shouldCreatePrivateLobbyWithInviteCode() {
        var gameId = new GameId("g1");
        var host = new PlayerId(UUID.randomUUID());

        Lobby privateLobby = Lobby.create(gameId, LobbyType.PRIVATE, 2, host);

        assertThat(privateLobby).isNotNull();
        assertThat(privateLobby.getType()).isEqualTo(LobbyType.PRIVATE);
        assertThat(privateLobby.getInviteCode()).isNotNull();
        assertThat(privateLobby.getPlayers()).containsExactly(host);
    }

    @Test
    void shouldCreateAiLobbySuccessfully() {
        var gameId = new GameId("g1");
        var host = new PlayerId(UUID.randomUUID());

        Lobby aiLobby = Lobby.create(gameId, LobbyType.AI, 2, host);

        assertThat(aiLobby).isNotNull();
        assertThat(aiLobby.getType()).isEqualTo(LobbyType.AI);
        assertThat(aiLobby.getPlayers()).containsExactly(host);
    }

    @Test
    void shouldThrowIfPlayerAlreadyInLobby() {
        var gameId = new GameId("g1");
        var host = new PlayerId(UUID.randomUUID());
        var existingLobby = Lobby.create(gameId, LobbyType.PUBLIC, 2, host);

        when(lobbyRepository.findLobbyByPlayerId(host))
                .thenReturn(Optional.of(existingLobby));

        assertThatThrownBy(() -> sut.createLobby(gameId, LobbyType.PUBLIC, host))
                .isInstanceOf(IllegalStateException.class)
                .hasMessage("Player is already in a lobby");

        verify(lobbyRepository).findLobbyByPlayerId(host);
    }

    @Test
    void shouldThrowWhenAddingPlayerToAiLobby() {
        var gameId = new GameId("g1");
        var host = new PlayerId(UUID.randomUUID());
        var newPlayer = new PlayerId(UUID.randomUUID());

        Lobby aiLobby = Lobby.create(gameId, LobbyType.AI, 2, host);

        assertThatThrownBy(() -> aiLobby.addPlayer(newPlayer))
                .isInstanceOf(IllegalStateException.class)
                .hasMessage("Cannot add players to an AI lobby");

        assertThat(aiLobby.getPlayers()).containsExactly(host);
    }

    @Test
    void shouldThrowWhenAddingPlayerToFullLobby() {
        var gameId = new GameId("g1");
        var host = new PlayerId(UUID.randomUUID());
        var extraPlayer = new PlayerId(UUID.randomUUID());

        Lobby lobby = Lobby.create(gameId, LobbyType.PUBLIC, 1, host);

        assertThatThrownBy(() -> lobby.addPlayer(extraPlayer))
                .isInstanceOf(IllegalStateException.class)
                .hasMessage("Lobby is full");

        assertThat(lobby.getPlayers()).containsExactly(host);
    }
}