package be.kdg.ipj3.anticorruptionlayer.domain.match;

import be.kdg.ipj3.anticorruptionlayer.domain.match.events.MatchIntegrityEvent;
import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

class MatchTest {

    @Test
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

    @Test
    void recordActivityShouldUpdateTimestamp() {
        // Arrange
        Match match = Match.start(new MatchId(UUID.randomUUID()), List.of(new UserId(UUID.randomUUID())));
        Instant initialActivity = match.getLastActivityAt();

        Instant newActivity = Instant.now().plus(1, java.time.temporal.ChronoUnit.MINUTES);

        // Act
        match.recordActivity(newActivity);

        // Assert
        assertEquals(newActivity, match.getLastActivityAt());
    }

    @Test
    void recordActivityShouldNotUpdateIfTimestampIsOlder() {
        // Arrange
        Match match = Match.start(new MatchId(UUID.randomUUID()), List.of(new UserId(UUID.randomUUID())));
        Instant originalActivity = Instant.now();
        match.recordActivity(originalActivity);

        Instant olderActivity = originalActivity.minus(5, java.time.temporal.ChronoUnit.MINUTES);

        // Act
        match.recordActivity(olderActivity);

        // Assert
        assertEquals(originalActivity, match.getLastActivityAt(), "Should not overwrite with an older timestamp");
    }

    @Test
    void timeoutShouldTransitionToAbortedAndDraw() {
        // Arrange
        UserId alice = new UserId(UUID.randomUUID());
        UserId bob = new UserId(UUID.randomUUID());
        Match match = Match.start(new MatchId(UUID.randomUUID()), List.of(alice, bob));
        match.updatePlayers(alice, bob);

        // Act
        match.timeout();

        // Assert
        assertEquals(MatchStatus.ABORTED, match.getStatus());
        assertTrue(match.getResult().isDraw());
        assertNotNull(match.getEndedAt());
    }
}
