package be.kdg.ipj3.tictactoe.backend.application;

import be.kdg.ipj3.tictactoe.backend.domain.match.Match;
import be.kdg.ipj3.tictactoe.backend.domain.match.MatchRepository;
import be.kdg.ipj3.tictactoe.backend.domain.match.MatchType;
import be.kdg.ipj3.tictactoe.backend.domain.session.SessionId;
import be.kdg.ipj3.tictactoe.backend.domain.session.events.SessionsCreatedEvent;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.context.ApplicationEventPublisher;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.*;
import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

@ExtendWith(MockitoExtension.class)
class MatchServiceUnitTest {

    @Mock
    private MatchRepository matchRepository;

    @InjectMocks
    private MatchService sut;

    @Mock
    private ApplicationEventPublisher publisher;

    @Test
    void handleSessionsCreatedShouldCreatePvpMatch() {
        // Arrange
        List<SessionId> sessionIds = List.of(
                new SessionId(UUID.fromString("00000000-0000-0000-0000-000000000100")),
                new SessionId(UUID.fromString("00000000-0000-0000-0000-000000000101"))
        );
        SessionsCreatedEvent event = new SessionsCreatedEvent(sessionIds, false); // PVP match

        // Act
        sut.handleSessionsCreated(event);

        // Assert
        ArgumentCaptor<Match> captor = ArgumentCaptor.forClass(Match.class);
        verify(matchRepository, times(1)).save(captor.capture());

        Match saved = captor.getValue();
        assertThat(saved.getSessionIds()).containsExactlyInAnyOrderElementsOf(sessionIds);
        assertThat(saved.getMatchType()).isEqualTo(MatchType.PVP);
        assertThat(saved.getBoard()).isNotNull();
    }

    @Test
    void handleSessionsCreatedShouldCreateAiMatch() {
        // Arrange
        List<SessionId> sessionIds = List.of(
                new SessionId(UUID.fromString("00000000-0000-0000-0000-000000000200"))
        );
        SessionsCreatedEvent event = new SessionsCreatedEvent(sessionIds, true); // AI

        // Act
        sut.handleSessionsCreated(event);

        // Assert
        ArgumentCaptor<Match> captor = ArgumentCaptor.forClass(Match.class);
        verify(matchRepository, times(1)).save(captor.capture());

        Match saved = captor.getValue();
        assertThat(saved.getSessionIds()).containsExactlyInAnyOrderElementsOf(sessionIds);
        assertThat(saved.getMatchType()).isEqualTo(MatchType.AI);
        assertThat(saved.getBoard()).isNotNull();
    }

    @Test
    void handleSessionsCreatedWithInsufficientSessionsShouldNotCreateMatch() {
        // Arrange
        List<SessionId> sessionIds = List.of(
                new SessionId(UUID.fromString("00000000-0000-0000-0000-000000000102"))
        );
        SessionsCreatedEvent event = new SessionsCreatedEvent(sessionIds, false); // PVP but only 1 session

        // Act & Assert
        assertThrows(IllegalArgumentException.class, () -> sut.handleSessionsCreated(event));

        // Assert
        verify(matchRepository, never()).save(any()); // No match should be saved

    }



}