package be.kdg.ipj3.tictactoe.backend.domain.match;

import be.kdg.ipj3.tictactoe.backend.domain.match.events.SymbolAssignedEvent;
import be.kdg.ipj3.tictactoe.backend.domain.session.SessionId;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

class MatchUnitTest {

    private Match match;

    @BeforeEach
    void setUp() {
        // Arrange: create a fresh Match for each test
        match = new Match();
    }

    @Test
    void startGameShouldInitializePvpMatch() {
        // Arrange
        List<SessionId> sessions = List.of(
               SessionId.create(),
                SessionId.create()
        );

        // Act
        match.startGame(sessions, MatchType.PVP, null);

        // Assert
        assert match.getMatchType() == MatchType.PVP;
        assert match.getSessionIds().size() == 2;
        assert match.getBoard() != null;
        assert match.getAiSymbol() == null;

        // Assert: exactly 3 domain events (2 SymbolAssignedEvent + 1 MatchStartedEvent)
        assert match.getDomainEvents().size() == 3;

        // Assert: one X and one O assigned
        long xCount =  match.getDomainEvents().stream()
                .filter(e -> e instanceof SymbolAssignedEvent)
                .map(e -> (SymbolAssignedEvent) e)
                .filter(e -> e.getAssignedSymbol() == Symbol.X)
                .count();

        long oCount =  match.getDomainEvents().stream()
                .filter(e -> e instanceof SymbolAssignedEvent)
                .map(e -> (SymbolAssignedEvent) e)
                .filter(e -> e.getAssignedSymbol() == Symbol.O)
                .count();

        assert xCount == 1;
        assert oCount == 1;

    }

    @Test
    void startGameShouldInitializeAiMatch() {
        // Arrange
        List<SessionId> sessions = List.of(SessionId.create());

        // Act
        match.startGame(sessions, MatchType.AI, "hard");

        // Assert
        assert match.getMatchType() == MatchType.AI;
        assert match.getSessionIds().size() == 1;
        assert match.getBoard() != null;
        assert match.getAiSymbol() != null;

        // Assert: exactly 2 domain events (1 SymbolAssignedEvent + 1 MatchStartedEvent)
        assert match.getDomainEvents().size() == 2;

        // assert that aiSymbol is different from assigned symbol in event
        SymbolAssignedEvent event = (SymbolAssignedEvent) match.getDomainEvents().stream()
                .filter(e -> e instanceof SymbolAssignedEvent)
                .findFirst()
                .orElseThrow();
        assert event.getAssignedSymbol() != match.getAiSymbol();
    }

    @Test
    void startGameShouldThrowIfMatchAlreadyStarted() {
        // Arrange
        List<SessionId> sessions = List.of(new SessionId(UUID.randomUUID()));
        match.startGame(sessions, MatchType.AI, "hard");

        // Act & Assert
        assertThrows(IllegalStateException.class, () ->
                match.startGame(sessions, MatchType.AI, "hard")
        );
    }

    @Test
    void startGameShouldThrowIfNoSessionsProvided() {
        // Arrange
        List<SessionId> sessions = List.of();

        // Act & Assert
        assertThrows(IllegalArgumentException.class, () ->
                match.startGame(sessions, MatchType.PVP, null)
        );
    }

    @Test
    void startGameShouldThrowIfPvpWithWrongNumberOfSessions() {
        // Arrange
        List<SessionId> sessions = List.of(SessionId.create()); // only 1 session

        // Act & Assert
        assertThrows(IllegalArgumentException.class, () ->
                match.startGame(sessions, MatchType.PVP, null)
        );
    }

    @Test
    void startGameShouldThrowIfAiWithWrongNumberOfSessions() {
        // Arrange
        List<SessionId> sessions = List.of(
                SessionId.create(),
                SessionId.create()
        ); // 2 sessions

        // Act & Assert
        assertThrows(IllegalArgumentException.class, () ->
                match.startGame(sessions, MatchType.AI, "hard")
        );
    }
}