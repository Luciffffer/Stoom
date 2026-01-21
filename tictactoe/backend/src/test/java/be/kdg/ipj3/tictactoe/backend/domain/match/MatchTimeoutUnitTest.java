package be.kdg.ipj3.tictactoe.backend.domain.match;

import be.kdg.ipj3.tictactoe.backend.domain.match.events.AbandonedEvent;
import be.kdg.ipj3.tictactoe.backend.domain.session.SessionId;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

public class MatchTimeoutUnitTest {

    @Test
    void expiredPlayerCausesOpponentToWin() {
        // setup
        Match match = new Match();
        SessionId p1 = SessionId.create();
        SessionId p2 = SessionId.create();

        match.startGame(List.of(p1, p2), MatchType.PVP, null);

        // force turn to p1
        match.switchPlayer(); // ensures both assigned
        match.switchPlayer(); // whichever results in valid state
        match.currentPlayer = p1;

        // act
        match.abandonDueToTimeout(p1);

        // assert
        assertThat(match.getIsOver()).isTrue();
        assertThat(match.getWinner()).isEqualTo(p2);

        assertThat(match.getDomainEvents())
                .anyMatch(e -> e instanceof AbandonedEvent);
    }

    @Test
    void abandonDoesNothingWhenMatchAlreadyOver() {
        Match match = new Match();
        SessionId p1 = SessionId.create();
        SessionId p2 = SessionId.create();

        match.startGame(List.of(p1, p2), MatchType.PVP, null);

        match.abandonDueToTimeout(p1);
        match.clearDomainEvents();

        // second call should not create new events
        match.abandonDueToTimeout(p1);

        assertThat(match.getDomainEvents()).isEmpty();
    }
}
