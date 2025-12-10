package be.kdg.ipj3.tictactoe.backend.domain.match;

import be.kdg.ipj3.tictactoe.backend.domain.match.events.MovePlayedEvent;
import be.kdg.ipj3.tictactoe.backend.domain.match.events.SymbolAssignedEvent;
import be.kdg.ipj3.tictactoe.backend.domain.match.events.WinnerDeclaredEvent;
import be.kdg.ipj3.tictactoe.backend.domain.match.exceptions.MatchAlreadyFinishedException;
import be.kdg.ipj3.tictactoe.backend.domain.session.SessionId;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;

public class MatchWinnerDetectionTest {

    private Match match;
    private SessionId p1;
    private SessionId p2;

    @BeforeEach
    void setUp() {
        p1 = SessionId.create();
        p2 = SessionId.create();

        match = new Match() {
            @Override
            protected void assignRandomSymbols() {
                addDomainEvent(new SymbolAssignedEvent(p1, Symbol.X));
                addDomainEvent(new SymbolAssignedEvent(p2, Symbol.O));
                this.currentPlayer = p1;

                try {
                    var m = Match.class.getDeclaredMethod("resetTurnTimes");
                    m.setAccessible(true);
                    m.invoke(this);
                } catch (Exception ignored) {}
            }
        };

        match.startGame(List.of(p1, p2), MatchType.PVP, null);
        match.clearDomainEvents();
    }

    @Test
    void playerXWinsHorizontally() {

        match.makeMove(p1, Symbol.X, 0, 0);
        match.makeMove(p2, Symbol.O, 1, 0);
        match.makeMove(p1, Symbol.X, 0, 1);
        match.makeMove(p2, Symbol.O, 1, 1);
        match.makeMove(p1, Symbol.X, 0, 2); // WIN

        assertThat(match.getIsOver()).isTrue();
        assertThat(match.getWinner()).isEqualTo(p1);

        // Last event must be WinnerDeclaredEvent
        var events = match.getDomainEvents();
        assertThat(events.get(events.size() - 1)).isInstanceOf(WinnerDeclaredEvent.class);

        WinnerDeclaredEvent winEvt = (WinnerDeclaredEvent) events.get(events.size() - 1);
        assertThat(winEvt.getWinnerSessionId()).isEqualTo(p1);
    }

    @Test
    void playerOWinsDiagonal() {

        // O wint van linksboven naar rechtsonder: (0,0), (1,1), (2,2)

        match.makeMove(p1, Symbol.X, 0, 1);   // X
        match.makeMove(p2, Symbol.O, 0, 0);   // O

        match.makeMove(p1, Symbol.X, 0, 2);   // X
        match.makeMove(p2, Symbol.O, 1, 1);   // O

        match.makeMove(p1, Symbol.X, 2, 0);   // X
        match.makeMove(p2, Symbol.O, 2, 2);   // O wint

        assertThat(match.getIsOver()).isTrue();
        assertThat(match.getWinner()).isEqualTo(p2);

        var events = match.getDomainEvents();
        assertThat(events.get(events.size() - 1)).isInstanceOf(WinnerDeclaredEvent.class);

        WinnerDeclaredEvent winEvt = (WinnerDeclaredEvent) events.get(events.size() - 1);
        assertThat(winEvt.getWinnerSessionId()).isEqualTo(p2);
    }

    @Test
    void afterWinnerNoMoreMovesAllowed() {

        match.makeMove(p1, Symbol.X, 0, 0);
        match.makeMove(p2, Symbol.O, 1, 0);
        match.makeMove(p1, Symbol.X, 0, 1);
        match.makeMove(p2, Symbol.O, 1, 1);
        match.makeMove(p1, Symbol.X, 0, 2); // WIN

        assertThat(match.getIsOver()).isTrue();

        assertThrows(MatchAlreadyFinishedException.class,
                () -> match.makeMove(p2, Symbol.O, 2, 2));
    }
}