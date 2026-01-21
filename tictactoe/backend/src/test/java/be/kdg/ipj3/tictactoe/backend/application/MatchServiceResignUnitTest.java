package be.kdg.ipj3.tictactoe.backend.application;

import be.kdg.ipj3.tictactoe.backend.domain.match.Match;
import be.kdg.ipj3.tictactoe.backend.domain.match.MatchRepository;
import be.kdg.ipj3.tictactoe.backend.domain.match.MatchType;
import be.kdg.ipj3.tictactoe.backend.domain.match.Symbol;
import be.kdg.ipj3.tictactoe.backend.domain.match.events.AbandonedEvent;
import be.kdg.ipj3.tictactoe.backend.domain.session.Session;
import be.kdg.ipj3.tictactoe.backend.domain.session.SessionId;
import be.kdg.ipj3.tictactoe.backend.domain.session.SessionRepository;
import be.kdg.ipj3.tictactoe.backend.infrastructure.client.AiPlayerClient;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.context.ApplicationEventPublisher;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.*;

class MatchServiceResignUnitTest {

    @Test
    void resignPublishesEventAndSavesMatch() {
        MatchRepository matchRepo = mock(MatchRepository.class);
        SessionRepository sessionRepo = mock(SessionRepository.class);
        ApplicationEventPublisher publisher = mock(ApplicationEventPublisher.class);
        AiPlayerClient client = mock(AiPlayerClient.class);

        MatchService service = new MatchService(matchRepo, sessionRepo, publisher, client);

        Match match = new Match();
        SessionId p1 = SessionId.create();
        SessionId p2 = SessionId.create();
        match.startGame(List.of(p1, p2), MatchType.PVP, null);
        match.clearDomainEvents();

        when(matchRepo.findById(match.getId())).thenReturn(Optional.of(match));

        Session session = mock(Session.class);
        when(session.getSymbol()).thenReturn(Symbol.X);
        when(sessionRepo.findById(p1)).thenReturn(Optional.of(session));

        // act
        service.resign(match.getId(), p1);

        // assert saved
        verify(matchRepo).save(match);

        // assert event published
        ArgumentCaptor<Object> captor = ArgumentCaptor.forClass(Object.class);
        verify(publisher, atLeastOnce()).publishEvent(captor.capture());

        assertThat(captor.getAllValues())
                .anyMatch(e -> e instanceof AbandonedEvent);

        assertThat(match.getWinner()).isEqualTo(p2);
        assertThat(match.getIsOver()).isTrue();
    }
}
