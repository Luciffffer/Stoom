package be.kdg.ipj3.tictactoe.backend.domain.match;

import be.kdg.ipj3.tictactoe.backend.domain.match.events.AbandonedEvent;
import be.kdg.ipj3.tictactoe.backend.domain.session.SessionId;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class MatchResignUnitTest {

    private Match match;
    private SessionId p1;
    private SessionId p2;

    @BeforeEach
    void setup() {
        match = new Match();
        p1 = SessionId.create();
        p2 = SessionId.create();

        match.startGame(List.of(p1, p2), MatchType.PVP, null);
        match.clearDomainEvents();
    }

    @Test
    void resignEndsMatchAndOpponentWins() {
        match.resign(p1);

        assertThat(match.getIsOver()).isTrue();
        assertThat(match.getWinner()).isEqualTo(p2);

        assertThat(match.getDomainEvents())
                .anyMatch(e -> e instanceof AbandonedEvent);

        AbandonedEvent evt = (AbandonedEvent) match.getDomainEvents()
                .stream()
                .filter(e -> e instanceof AbandonedEvent)
                .findFirst()
                .orElseThrow();

        assertThat(evt.getLoser()).isEqualTo(p1);
        assertThat(evt.getWinner()).isEqualTo(p2);
        assertThat(evt.getReason()).contains("resigned");
    }

    @Test
    void resignDoesNothingIfMatchAlreadyOver() {
        match.resign(p1);
        match.clearDomainEvents();

        match.resign(p1);

        assertThat(match.getDomainEvents()).isEmpty();
    }
}