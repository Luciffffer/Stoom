package be.kdg.ipj3.platform.backend.lobby.lobby.application;

import be.kdg.ipj3.platform.backend.lobby.lobby.domain.game.GameId;
import be.kdg.ipj3.platform.backend.lobby.lobby.domain.lobby.Lobby;
import be.kdg.ipj3.platform.backend.lobby.lobby.domain.lobby.LobbyRepository;
import be.kdg.ipj3.platform.backend.lobby.lobby.domain.lobby.LobbyType;
import be.kdg.ipj3.platform.backend.lobby.lobby.domain.lobby.player.PlayerId;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.UUID;

import static org.mockito.Mockito.*;
import static org.junit.jupiter.api.Assertions.*;

class LobbyMergeServiceTest {

    private LobbyRepository lobbyRepository;
    private LobbyMergeService lobbyMergeService;

    @BeforeEach
    void setUp() {
        lobbyRepository = mock(LobbyRepository.class);
        lobbyMergeService = new LobbyMergeService(lobbyRepository);
    }


    @Test
    void shouldMergeTwoCompatibleLobbiesAndRemoveEmptyLobby() {
        // ARRANGE
        GameId gameId = new GameId("g1");
        PlayerId player1 = new PlayerId(UUID.randomUUID());
        PlayerId player2 = new PlayerId(UUID.randomUUID());

        Lobby lobbyA = Lobby.create(gameId, LobbyType.PUBLIC, 2, player1);
        Lobby lobbyB = Lobby.create(gameId, LobbyType.PUBLIC, 2, player2);

        when(lobbyRepository.findAllPublicLobbiesInPreGameStatus())
                .thenReturn(List.of(lobbyA, lobbyB));

        // ACT
        lobbyMergeService.mergeLobbies();

        // ASSERT
        assertEquals(2, lobbyA.getHumanPlayers().size());
        assertTrue(lobbyA.getHumanPlayers().stream().anyMatch(p -> p.getPlayerId().equals(player1)));
        assertTrue(lobbyA.getHumanPlayers().stream().anyMatch(p -> p.getPlayerId().equals(player2)));

        verify(lobbyRepository).delete(lobbyB);
        verify(lobbyRepository).save(lobbyA);
    }

    @Test
    void shouldNotMergeIncompatibleLobbies() {
        // ARRANGE
        GameId gameId = new GameId("g1");
        PlayerId player1 = new PlayerId(UUID.randomUUID());
        PlayerId player2 = new PlayerId(UUID.randomUUID());

        Lobby lobbyA = Lobby.create(gameId, LobbyType.PUBLIC, 1, player1); // full
        Lobby lobbyB = Lobby.create(gameId, LobbyType.PUBLIC, 2, player2);

        when(lobbyRepository.findAllPublicLobbiesInPreGameStatus())
                .thenReturn(List.of(lobbyA, lobbyB));

        // ACT
        lobbyMergeService.mergeLobbies();

        // ASSERT
        assertEquals(1, lobbyA.getHumanPlayers().size());
        assertEquals(1, lobbyB.getHumanPlayers().size());
        assertTrue(lobbyA.getHumanPlayers().stream().anyMatch(p -> p.getPlayerId().equals(player1)));
        assertTrue(lobbyB.getHumanPlayers().stream().anyMatch(p -> p.getPlayerId().equals(player2)));

        verify(lobbyRepository, never()).delete(any());
        verify(lobbyRepository, never()).save(any(Lobby.class));
    }
}