package be.kdg.ipj3.tictactoe.backend.domain.match;

import be.kdg.ipj3.tictactoe.backend.domain.match.events.DrawEvent;
import be.kdg.ipj3.tictactoe.backend.domain.match.events.MovePlayedEvent;
import be.kdg.ipj3.tictactoe.backend.domain.match.events.SymbolAssignedEvent;
import be.kdg.ipj3.tictactoe.backend.domain.match.exceptions.MatchAlreadyFinishedException;
import be.kdg.ipj3.tictactoe.backend.domain.session.SessionId;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;

public class MatchDrawDetectionTest {

    private Match match;
    private SessionId p1;
    private SessionId p2;

    @BeforeEach
    void setUp() {
        p1 = SessionId.create();
        p2 = SessionId.create();

        // deterministic setup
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
    void fullBoardWithNoWinnerEndsInDraw() {
        // Fill board except last cell (2,2)
        match.getBoard().makeMove(0,0, Symbol.X);
        match.getBoard().makeMove(0,1, Symbol.O);
        match.getBoard().makeMove(0,2, Symbol.X);
        match.getBoard().makeMove(1,0, Symbol.X);
        match.getBoard().makeMove(1,1, Symbol.O);
        match.getBoard().makeMove(1,2, Symbol.X);
        match.getBoard().makeMove(2,0, Symbol.O);
        match.getBoard().makeMove(2,1, Symbol.X);

        // Last move by p1
        match.makeMove(p1, Symbol.O, 2, 2);

        assertThat(match.getIsOver()).isTrue();
        assertThat(match.getWinner()).isNull();

        // Events: last event should be DrawEvent
        var events = match.getDomainEvents();
        assertThat(events.get(events.size() - 1)).isInstanceOf(DrawEvent.class);

        // MovePlayedEvent is also published
        assertThat(events.get(events.size() - 2)).isInstanceOf(MovePlayedEvent.class);

        // currentPlayer should not change after draw
        assertThat(match.getCurrentPlayer()).isEqualTo(p1);
    }

    @Test
    void boardNotFullDoesNotTriggerDraw() {
        // Make some moves but board not full
        match.makeMove(p1, Symbol.X, 0, 0);
        match.makeMove(p2, Symbol.O, 0, 1);

        assertThat(match.getIsOver()).isFalse();

        // No DrawEvent published
        boolean drawEventExists = match.getDomainEvents().stream()
                .anyMatch(e -> e instanceof DrawEvent);
        assertThat(drawEventExists).isFalse();
    }

    @Test
    void cannotMoveAfterDraw() {
        // Fill board to draw
        match.getBoard().makeMove(0,0, Symbol.X);
        match.getBoard().makeMove(0,1, Symbol.O);
        match.getBoard().makeMove(0,2, Symbol.X);
        match.getBoard().makeMove(1,0, Symbol.X);
        match.getBoard().makeMove(1,1, Symbol.O);
        match.getBoard().makeMove(1,2, Symbol.X);
        match.getBoard().makeMove(2,0, Symbol.O);
        match.getBoard().makeMove(2,1, Symbol.X);

        match.makeMove(p1, Symbol.O, 2, 2); // triggers draw

        assertThrows(MatchAlreadyFinishedException.class,
                () -> match.makeMove(p2, Symbol.X, 0, 0));

        // No extra events should be published
        assertThat(match.getDomainEvents()).hasSize(2);
    }
}