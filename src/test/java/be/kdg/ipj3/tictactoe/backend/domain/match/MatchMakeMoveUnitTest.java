package be.kdg.ipj3.tictactoe.backend.domain.match;

import be.kdg.ipj3.tictactoe.backend.domain.match.events.MovePlayedEvent;
import be.kdg.ipj3.tictactoe.backend.domain.match.events.SymbolAssignedEvent;
import be.kdg.ipj3.tictactoe.backend.domain.match.exceptions.InvalidMoveException;
import be.kdg.ipj3.tictactoe.backend.domain.match.exceptions.NotYourTurnException;
import be.kdg.ipj3.tictactoe.backend.domain.session.SessionId;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;

public class MatchMakeMoveUnitTest {

    private Match match;
    private SessionId p1;
    private SessionId p2;

    @BeforeEach
    void setUp() {
        p1 = SessionId.create();
        p2 = SessionId.create();

        // Override randomness in test
        match = new Match() {
            @Override
            protected void assignRandomSymbols() {
                // deterministic symbols
                addDomainEvent(new SymbolAssignedEvent(p1, Symbol.X));
                addDomainEvent(new SymbolAssignedEvent(p2, Symbol.O));

                // always start with p1
                this.currentPlayer = p1;

                // required for timers
                try {
                    var method = Match.class.getDeclaredMethod("resetTurnTimes");
                    method.setAccessible(true);
                    method.invoke(this);
                } catch (Exception e) {
                    throw new RuntimeException(e);
                }
            }
        };

        match.startGame(List.of(p1, p2), MatchType.PVP, null);

        // Clear events for clean start
        match.clearDomainEvents();
    }

    @Test
    void playerCanMakeAValidMove() {
        match.makeMove(p1, Symbol.X, 1, 1);

        // Assert board
        assertThat(match.getBoard().getGrid()[1][1]).isEqualTo(Symbol.X.name());

        // Assert turn switched
        assertThat(match.getCurrentPlayer()).isEqualTo(p2);

        // Assert exactly one MovePlayedEvent
        assertThat(match.getDomainEvents()).hasSize(1);

        MovePlayedEvent evt = (MovePlayedEvent) match.getDomainEvents().get(0);
        assertThat(evt.getPlayedBy()).isEqualTo(p1);
        assertThat(evt.getRow()).isEqualTo(1);
        assertThat(evt.getCol()).isEqualTo(1);
        assertThat(evt.getSymbol()).isEqualTo(Symbol.X);
        assertThat(evt.getNextPlayerId()).isEqualTo(p2);
    }

    @Test
    void playerCannotMoveOutOfTurn() {
        assertThrows(NotYourTurnException.class,
                () -> match.makeMove(p2, Symbol.O, 0, 0));

        // No board change
        assertThat(match.getBoard().getGrid()[0][0]).isNull();

        // Turn stays with p1
        assertThat(match.getCurrentPlayer()).isEqualTo(p1);

        // No new events
        assertThat(match.getDomainEvents()).isEmpty();
    }

    @Test
    void cannotMoveOnOccupiedCell() {
        // First valid move
        match.makeMove(p1, Symbol.X, 1, 1);

        // Clear events caused by the valid move
        match.clearDomainEvents();

        assertThrows(InvalidMoveException.class,
                () -> match.makeMove(p2, Symbol.O, 1, 1));

        // Board unchanged
        assertThat(match.getBoard().getGrid()[1][1]).isEqualTo(Symbol.X.name());

        // Turn should still be p2
        assertThat(match.getCurrentPlayer()).isEqualTo(p2);

        // No new events
        assertThat(match.getDomainEvents()).isEmpty();
    }

    @Test
    void cannotMoveOutOfBounds() {
        assertThrows(InvalidMoveException.class,
                () -> match.makeMove(p1, Symbol.X, 3, 0));

        assertThat(match.getDomainEvents()).isEmpty();
    }
}