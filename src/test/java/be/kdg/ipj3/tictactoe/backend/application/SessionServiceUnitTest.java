package be.kdg.ipj3.tictactoe.backend.application;

import be.kdg.ipj3.tictactoe.backend.domain.UserId;
import be.kdg.ipj3.tictactoe.backend.domain.match.MatchRepository;
import be.kdg.ipj3.tictactoe.backend.domain.match.Symbol;
import be.kdg.ipj3.tictactoe.backend.domain.match.events.SymbolAssignedEvent;
import be.kdg.ipj3.tictactoe.backend.domain.session.Session;
import be.kdg.ipj3.tictactoe.backend.domain.session.SessionId;
import be.kdg.ipj3.tictactoe.backend.domain.session.SessionRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.context.ApplicationEventPublisher;

import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class SessionServiceUnitTest {

    @Mock
    private SessionRepository sessionRepository;

    @Mock
    private ApplicationEventPublisher publisher;

    @InjectMocks
    private SessionService sut;


    @Test
    void handleSymbolAssignedShouldUpdateSessionSymbol() {
        // Arrange
        SessionId sessionId = new SessionId(UUID.fromString("00000000-0000-0000-0000-000000000300"));
        Session session = new Session(sessionId, UserId.create(), "Joske");
        given(sessionRepository.findById(sessionId)).willReturn(Optional.of(session));

        SymbolAssignedEvent event = new SymbolAssignedEvent(sessionId, Symbol.X);

        // Act
        sut.handleSymbolAssigned(event);

        // Assert
        ArgumentCaptor<Session> captor = ArgumentCaptor.forClass(Session.class);
        verify(sessionRepository, times(1)).save(captor.capture());

        Session saved = captor.getValue();
        assertThat(saved.getSymbol()).isEqualTo(Symbol.X);
    }


    @Test
    void handleSymbolAssignedShouldNotOverwriteExistingSymbol() {
        // Arrange
        SessionId sessionId = new SessionId(UUID.fromString("00000000-0000-0000-0000-000000000302"));
        Session session = new Session(sessionId, UserId.create(), "Joske");
        session.assignSymbol(Symbol.X); // already assigned
        given(sessionRepository.findById(sessionId)).willReturn(Optional.of(session));

        SymbolAssignedEvent event = new SymbolAssignedEvent(sessionId, Symbol.O);

        // Act & Assert
        assertThrows(IllegalStateException.class, () -> sut.handleSymbolAssigned(event));

        verify(sessionRepository, times(0)).save(any());
    }

    @Test
    void handleSymbolAssignedShouldThrowIfSymbolIsNull() {
        // Arrange
        SessionId sessionId = new SessionId(UUID.fromString("00000000-0000-0000-0000-000000000303"));
        Session session = new Session(sessionId, UserId.create(), "Joske");
        given(sessionRepository.findById(sessionId)).willReturn(Optional.of(session));

        SymbolAssignedEvent event = new SymbolAssignedEvent(sessionId, null);

        // Act & Assert
        assertThrows(IllegalArgumentException.class, () -> sut.handleSymbolAssigned(event));

        verify(sessionRepository, times(0)).save(any());
    }

}