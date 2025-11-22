package be.kdg.ipj3.tictactoe.backend.domain.match;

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
        match.startGame(sessions, MatchType.PVP);

        // Assert
        assert match.getMatchType() == MatchType.PVP;
        assert match.getSessionIds().size() == 2;
        assert match.getBoard() != null;
    }

    @Test
    void startGameShouldInitializeAiMatch() {
        // Arrange
        List<SessionId> sessions = List.of(SessionId.create());

        // Act
        match.startGame(sessions, MatchType.AI);

        // Assert
        assert match.getMatchType() == MatchType.AI;
        assert match.getSessionIds().size() == 1;
        assert match.getBoard() != null;
    }

    @Test
    void startGameShouldThrowIfMatchAlreadyStarted() {
        // Arrange
        List<SessionId> sessions = List.of(new SessionId(UUID.randomUUID()));
        match.startGame(sessions, MatchType.AI);

        // Act & Assert
        assertThrows(IllegalStateException.class, () ->
                match.startGame(sessions, MatchType.AI)
        );
    }

    @Test
    void startGameShouldThrowIfNoSessionsProvided() {
        // Arrange
        List<SessionId> sessions = List.of();

        // Act & Assert
        assertThrows(IllegalArgumentException.class, () ->
                match.startGame(sessions, MatchType.PVP)
        );
    }

    @Test
    void startGameShouldThrowIfPvpWithWrongNumberOfSessions() {
        // Arrange
        List<SessionId> sessions = List.of(SessionId.create()); // only 1 session

        // Act & Assert
        assertThrows(IllegalArgumentException.class, () ->
                match.startGame(sessions, MatchType.PVP)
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
                match.startGame(sessions, MatchType.AI)
        );
    }
}