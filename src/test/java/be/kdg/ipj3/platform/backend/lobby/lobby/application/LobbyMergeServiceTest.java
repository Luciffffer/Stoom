package be.kdg.ipj3.platform.backend.lobby.lobby.application;

import be.kdg.ipj3.platform.backend.common.domain.DomainEventPublisher;
import be.kdg.ipj3.platform.backend.game.api.GameId;
import be.kdg.ipj3.platform.backend.game.api.MultiplayerType;
import be.kdg.ipj3.platform.backend.lobby.lobby.domain.lobby.Lobby;
import be.kdg.ipj3.platform.backend.lobby.lobby.domain.lobby.LobbyRepository;
import be.kdg.ipj3.platform.backend.lobby.lobby.domain.lobby.LobbyType;
import be.kdg.ipj3.platform.backend.lobby.lobby.domain.lobby.player.PlayerId;
import be.kdg.ipj3.platform.backend.lobby.lobby.application.GreedyLobbyMergeStrategy;
import be.kdg.ipj3.platform.backend.lobby.lobby.domain.lobby.merge.LobbyMergeStrategy;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.UUID;

import static org.mockito.Mockito.*;
import static org.junit.jupiter.api.Assertions.*;

class LobbyMergeServiceTest {

    private LobbyRepository lobbyRepository;
    private DomainEventPublisher domainEventPublisher;
    private LobbyMergeService lobbyMergeService;

    @BeforeEach
    void setUp() {
        lobbyRepository = mock(LobbyRepository.class);
        domainEventPublisher = mock(DomainEventPublisher.class);
        LobbyMergeStrategy strategy = new GreedyLobbyMergeStrategy();
        lobbyMergeService = new LobbyMergeService(lobbyRepository, domainEventPublisher, strategy);
    }


    @Test
    void shouldMergeTwoCompatibleLobbiesAndRemoveEmptyLobby() {
        // ARRANGE
        GameId gameId = new GameId("g1");
        PlayerId player1 = new PlayerId(UUID.randomUUID());
        PlayerId player2 = new PlayerId(UUID.randomUUID());

        Lobby lobbyA = Lobby.create(gameId, LobbyType.PUBLIC, 2, player1, MultiplayerType.ONLINE);
        Lobby lobbyB = Lobby.create(gameId, LobbyType.PUBLIC, 2, player2, MultiplayerType.ONLINE);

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

        // Verify domain events were published for both lobbies
        verify(domainEventPublisher).publishEvents(lobbyB); // LobbyMergedEvent
        verify(domainEventPublisher).publishEvents(lobbyA); // LobbyUpdatedEvent
    }

    @Test
    void shouldNotMergeIncompatibleLobbies() {
        // ARRANGE
        GameId gameId = new GameId("g1");
        PlayerId player1 = new PlayerId(UUID.randomUUID());
        PlayerId player2 = new PlayerId(UUID.randomUUID());

        Lobby lobbyA = Lobby.create(gameId, LobbyType.PUBLIC, 1, player1, MultiplayerType.ONLINE); // full
        Lobby lobbyB = Lobby.create(gameId, LobbyType.PUBLIC, 2, player2, MultiplayerType.ONLINE);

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

        verify(domainEventPublisher, never()).publishEvents(any());
    }

    @Test
    void shouldHandleComplexMergeScenarioWithManyLobbies() {
        // ARRANGE
        GameId tictactoe = new GameId("tictactoe");
        GameId chess = new GameId("chess");
        GameId checkers = new GameId("checkers");

        // TicTacToe lobbies (2 players max)
        PlayerId ttt1 = new PlayerId(UUID.randomUUID());
        PlayerId ttt2 = new PlayerId(UUID.randomUUID());
        PlayerId ttt3 = new PlayerId(UUID.randomUUID());
        PlayerId ttt4 = new PlayerId(UUID.randomUUID());
        PlayerId ttt5 = new PlayerId(UUID.randomUUID());

        Lobby tttLobby1 = Lobby.create(tictactoe, LobbyType.PUBLIC, 2, ttt1, MultiplayerType.ONLINE);
        Lobby tttLobby2 = Lobby.create(tictactoe, LobbyType.PUBLIC, 2, ttt2, MultiplayerType.ONLINE);
        Lobby tttLobby3 = Lobby.create(tictactoe, LobbyType.PUBLIC, 2, ttt3, MultiplayerType.ONLINE);
        Lobby tttLobby4 = Lobby.create(tictactoe, LobbyType.PUBLIC, 2, ttt4, MultiplayerType.ONLINE);
        Lobby tttLobby5 = Lobby.create(tictactoe, LobbyType.PUBLIC, 2, ttt5, MultiplayerType.ONLINE);

        // Chess lobbies (4 players max for this test)
        PlayerId chess1 = new PlayerId(UUID.randomUUID());
        PlayerId chess2 = new PlayerId(UUID.randomUUID());
        PlayerId chess3 = new PlayerId(UUID.randomUUID());
        PlayerId chess4 = new PlayerId(UUID.randomUUID());
        PlayerId chess5 = new PlayerId(UUID.randomUUID());
        PlayerId chess6 = new PlayerId(UUID.randomUUID());
        PlayerId chess7 = new PlayerId(UUID.randomUUID());

        Lobby chessLobby1 = Lobby.create(chess, LobbyType.PUBLIC, 4, chess1, MultiplayerType.ONLINE);
        Lobby chessLobby2 = Lobby.create(chess, LobbyType.PUBLIC, 4, chess2, MultiplayerType.ONLINE);
        Lobby chessLobby3 = Lobby.create(chess, LobbyType.PUBLIC, 4, chess3, MultiplayerType.ONLINE);
        Lobby chessLobby4 = Lobby.create(chess, LobbyType.PUBLIC, 4, chess4, MultiplayerType.ONLINE);
        chessLobby4.addPlayer(chess5); // This lobby has 2 players
        Lobby chessLobby5 = Lobby.create(chess, LobbyType.PUBLIC, 4, chess6, MultiplayerType.ONLINE);
        chessLobby5.addPlayer(chess7); // This lobby has 2 players

        // Checkers lobbies (2 players max)
        PlayerId checkers1 = new PlayerId(UUID.randomUUID());
        PlayerId checkers2 = new PlayerId(UUID.randomUUID());
        PlayerId checkers3 = new PlayerId(UUID.randomUUID());

        Lobby checkersLobby1 = Lobby.create(checkers, LobbyType.PUBLIC, 2, checkers1, MultiplayerType.ONLINE);
        Lobby checkersLobby2 = Lobby.create(checkers, LobbyType.PUBLIC, 2, checkers2, MultiplayerType.ONLINE);
        Lobby checkersLobby3 = Lobby.create(checkers, LobbyType.PUBLIC, 2, checkers3, MultiplayerType.ONLINE);

        when(lobbyRepository.findAllPublicLobbiesInPreGameStatus())
                .thenReturn(List.of(
                        tttLobby1, tttLobby2, tttLobby3, tttLobby4, tttLobby5,
                        chessLobby1, chessLobby2, chessLobby3, chessLobby4, chessLobby5,
                        checkersLobby1, checkersLobby2, checkersLobby3
                ));

        // ACT
        lobbyMergeService.mergeLobbies();

        // ASSERT - TicTacToe lobbies
        // tttLobby1 should have merged with tttLobby2 (both full now)
        assertEquals(2, tttLobby1.getHumanPlayers().size(), "tttLobby1 should have 2 players");
        assertTrue(tttLobby1.getHumanPlayers().stream().anyMatch(p -> p.getPlayerId().equals(ttt1)));
        assertTrue(tttLobby1.getHumanPlayers().stream().anyMatch(p -> p.getPlayerId().equals(ttt2)));
        assertEquals(0, tttLobby2.getHumanPlayers().size(), "tttLobby2 should be empty");

        // tttLobby3 should have merged with tttLobby4 (both full now)
        assertEquals(2, tttLobby3.getHumanPlayers().size(), "tttLobby3 should have 2 players");
        assertTrue(tttLobby3.getHumanPlayers().stream().anyMatch(p -> p.getPlayerId().equals(ttt3)));
        assertTrue(tttLobby3.getHumanPlayers().stream().anyMatch(p -> p.getPlayerId().equals(ttt4)));
        assertEquals(0, tttLobby4.getHumanPlayers().size(), "tttLobby4 should be empty");

        // tttLobby5 should remain with 1 player (no one to merge with)
        assertEquals(1, tttLobby5.getHumanPlayers().size(), "tttLobby5 should still have 1 player");
        assertTrue(tttLobby5.getHumanPlayers().stream().anyMatch(p -> p.getPlayerId().equals(ttt5)));

        // ASSERT - Chess lobbies
        // With "Largest First" strategy:
        // chessLobby4 (size 2) and chessLobby5 (size 2) are prioritized.
        // chessLobby4 merges with chessLobby5 -> chessLobby4 becomes full (4), chessLobby5 empty.
        assertEquals(4, chessLobby4.getHumanPlayers().size(), "chessLobby4 should have 4 players (merged with lobby 5)");
        assertTrue(chessLobby4.getHumanPlayers().stream().anyMatch(p -> p.getPlayerId().equals(chess4))); // Original
        assertTrue(chessLobby4.getHumanPlayers().stream().anyMatch(p -> p.getPlayerId().equals(chess5))); // Original
        assertTrue(chessLobby4.getHumanPlayers().stream().anyMatch(p -> p.getPlayerId().equals(chess6))); // From Lobby 5
        assertTrue(chessLobby4.getHumanPlayers().stream().anyMatch(p -> p.getPlayerId().equals(chess7))); // From Lobby 5

        // chessLobby5 should be empty
        assertEquals(0, chessLobby5.getHumanPlayers().size(), "chessLobby5 should be empty");

        // Remaining: chessLobby1, 2, 3 (all size 1).
        // chessLobby1 merges with chessLobby2 -> size 2.
        // chessLobby1 merges with chessLobby3 -> size 3.
        assertEquals(3, chessLobby1.getHumanPlayers().size(), "chessLobby1 should have 3 players (merged with 2 and 3)");
        assertTrue(chessLobby1.getHumanPlayers().stream().anyMatch(p -> p.getPlayerId().equals(chess1)));
        assertTrue(chessLobby1.getHumanPlayers().stream().anyMatch(p -> p.getPlayerId().equals(chess2)));
        assertTrue(chessLobby1.getHumanPlayers().stream().anyMatch(p -> p.getPlayerId().equals(chess3)));

        // chessLobby2 and chessLobby3 should be empty
        assertEquals(0, chessLobby2.getHumanPlayers().size(), "chessLobby2 should be empty");
        assertEquals(0, chessLobby3.getHumanPlayers().size(), "chessLobby3 should be empty");

        // ASSERT - Checkers lobbies
        // checkersLobby1 should have merged with checkersLobby2 (both full now)
        assertEquals(2, checkersLobby1.getHumanPlayers().size(), "checkersLobby1 should have 2 players");
        assertTrue(checkersLobby1.getHumanPlayers().stream().anyMatch(p -> p.getPlayerId().equals(checkers1)));
        assertTrue(checkersLobby1.getHumanPlayers().stream().anyMatch(p -> p.getPlayerId().equals(checkers2)));
        assertEquals(0, checkersLobby2.getHumanPlayers().size(), "checkersLobby2 should be empty");

        // checkersLobby3 should remain with 1 player
        assertEquals(1, checkersLobby3.getHumanPlayers().size(), "checkersLobby3 should still have 1 player");
        assertTrue(checkersLobby3.getHumanPlayers().stream().anyMatch(p -> p.getPlayerId().equals(checkers3)));

        // Verify deletions - all empty lobbies should be deleted
        verify(lobbyRepository).delete(tttLobby2);
        verify(lobbyRepository).delete(tttLobby4);
        verify(lobbyRepository).delete(chessLobby2);
        verify(lobbyRepository).delete(chessLobby3);
        verify(lobbyRepository).delete(chessLobby5);
        verify(lobbyRepository).delete(checkersLobby2);

        // Verify saves - all modified lobbies should be saved
        verify(lobbyRepository, atLeast(1)).save(tttLobby1);
        verify(lobbyRepository, atLeast(1)).save(tttLobby3);
        verify(lobbyRepository, atLeast(1)).save(chessLobby1);
        verify(lobbyRepository, atLeast(1)).save(chessLobby4);
        verify(lobbyRepository, atLeast(1)).save(checkersLobby1);

        // Verify domain events were published for merged lobbies
        verify(domainEventPublisher, atLeast(1)).publishEvents(tttLobby2); // LobbyMergedEvent
        verify(domainEventPublisher, atLeast(1)).publishEvents(tttLobby4); // LobbyMergedEvent
        verify(domainEventPublisher, atLeast(1)).publishEvents(chessLobby2); // LobbyMergedEvent
        verify(domainEventPublisher, atLeast(1)).publishEvents(chessLobby3); // LobbyMergedEvent
        verify(domainEventPublisher, atLeast(1)).publishEvents(chessLobby5); // LobbyMergedEvent
        verify(domainEventPublisher, atLeast(1)).publishEvents(checkersLobby2); // LobbyMergedEvent

        // Verify domain events were published for updated lobbies
        verify(domainEventPublisher, atLeast(1)).publishEvents(tttLobby1); // LobbyUpdatedEvent
        verify(domainEventPublisher, atLeast(1)).publishEvents(tttLobby3); // LobbyUpdatedEvent
        verify(domainEventPublisher, atLeast(1)).publishEvents(chessLobby1); // LobbyUpdatedEvent
        verify(domainEventPublisher, atLeast(1)).publishEvents(chessLobby4); // LobbyUpdatedEvent
        verify(domainEventPublisher, atLeast(1)).publishEvents(checkersLobby1); // LobbyUpdatedEvent
    }
}

