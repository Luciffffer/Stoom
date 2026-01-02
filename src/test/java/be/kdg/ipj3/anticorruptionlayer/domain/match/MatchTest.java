package be.kdg.ipj3.anticorruptionlayer.domain.match;

import be.kdg.ipj3.anticorruptionlayer.domain.match.events.MatchIntegrityEvent;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

class MatchTest {

    @Test
    @DisplayName("External game assigns authorized players to a match")
    void shouldCorrectlyAssignAuthorizedPlayers() {
        // Arrange
        MatchId matchId = MatchId.create();
        UserId alice = new UserId(UUID.randomUUID());
        UserId bob = new UserId(UUID.randomUUID());
        Match match = Match.start(matchId, List.of(alice, bob));

        // Act
        match.updatePlayers(alice, bob);

        // Assert
        assertEquals(alice, match.getWhitePlayerId());
        assertEquals(bob, match.getBlackPlayerId());
        assertFalse(match.hasIntegrityViolation());
    }

    @Test
    @DisplayName("External game assigns an unauthorized player to a match")
    void shouldFlagIntegrityViolationForUnauthorizedPlayer() {
        // Arrange
        MatchId matchId = MatchId.create();
        UserId alice = new UserId(UUID.randomUUID());
        UserId bob = new UserId(UUID.randomUUID());
        UserId malory = new UserId(UUID.randomUUID());
        Match match = Match.start(matchId, List.of(alice, bob));

        // Act
        match.updatePlayers(alice, malory);

        // Assert
        assertEquals(alice, match.getWhitePlayerId());
        assertEquals(malory, match.getBlackPlayerId());
        assertTrue(match.hasIntegrityViolation());
        
        var events = match.getDomainEvents();
        assertTrue(events.stream().anyMatch(e -> 
            e instanceof MatchIntegrityEvent && ((MatchIntegrityEvent) e).getHasIntegrityViolation()
        ));
    }

    @Test
    @DisplayName("System corrects an existing integrity violation")
    void shouldClearIntegrityViolationWhenCorrected() {
        // Arrange
        MatchId matchId = MatchId.create();
        UserId alice = new UserId(UUID.randomUUID());
        UserId bob = new UserId(UUID.randomUUID());
        UserId malory = new UserId(UUID.randomUUID());
        Match match = Match.start(matchId, List.of(alice, bob));
        match.updatePlayers(alice, malory);
        assertTrue(match.hasIntegrityViolation());
        match.clearDomainEvents();

        // Act
        match.updatePlayers(alice, bob);

        // Assert
        assertFalse(match.hasIntegrityViolation());
        var events = match.getDomainEvents();
        assertTrue(events.stream().anyMatch(e -> 
            e instanceof MatchIntegrityEvent && !((MatchIntegrityEvent) e).getHasIntegrityViolation()
        ));
    }
}
