package be.kdg.ipj3.tictactoe.backend.application;

import be.kdg.ipj3.tictactoe.backend.domain.match.Match;
import be.kdg.ipj3.tictactoe.backend.domain.match.MatchRepository;
import be.kdg.ipj3.tictactoe.backend.domain.match.MatchType;
import be.kdg.ipj3.tictactoe.backend.domain.match.events.AbandonedEvent;
import be.kdg.ipj3.tictactoe.backend.domain.session.SessionId;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.context.ApplicationEventPublisher;

import java.time.LocalDateTime;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.*;

public class MatchTimeoutSchedulerTest {

    @Test
    void schedulerAbandonsExpiredMatches() {
        var repo = mock(MatchRepository.class);
        ApplicationEventPublisher publisher = mock(ApplicationEventPublisher.class);

        MatchTimeoutScheduler scheduler = new MatchTimeoutScheduler(repo, publisher);

        // build match
        Match match = new Match();
        SessionId p1 = SessionId.create();
        SessionId p2 = SessionId.create();
        match.startGame(List.of(p1, p2), MatchType.PVP, null);

        match._setCurrentPlayerForTest(p1);
        match._setTurnEndsAtForTest(LocalDateTime.now().minusSeconds(5)); // EXPIRED

        when(repo.findByIsOverFalse()).thenReturn(List.of(match));

        // act
        scheduler.checkTurnTimeouts();

        // assert events published
        ArgumentCaptor<Object> captor = ArgumentCaptor.forClass(Object.class);
        verify(publisher, atLeastOnce()).publishEvent(captor.capture());

        assertThat(captor.getAllValues())
                .anyMatch(e -> e instanceof AbandonedEvent);

        assertThat(match.getWinner()).isEqualTo(p2);
        assertThat(match.getIsOver()).isTrue();

        verify(repo).save(match);
    }

    @Test
    void schedulerDoesNothingWhenNoMatchExpired() {
        MatchRepository repo = mock(MatchRepository.class);
        ApplicationEventPublisher publisher = mock(ApplicationEventPublisher.class);

        MatchTimeoutScheduler scheduler = new MatchTimeoutScheduler(repo, publisher);

        Match match = new Match();
        SessionId p1 = SessionId.create();
        SessionId p2 = SessionId.create();
        match.startGame(List.of(p1, p2), MatchType.PVP, null);

        match._setTurnEndsAtForTest(LocalDateTime.now().plusSeconds(20)); // NOT EXPIRED

        when(repo.findByIsOverFalse()).thenReturn(List.of(match));

        scheduler.checkTurnTimeouts();

        verifyNoInteractions(publisher);
        verify(repo, never()).save(any());
    }
}
