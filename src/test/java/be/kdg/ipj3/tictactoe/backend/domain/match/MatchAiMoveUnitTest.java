package be.kdg.ipj3.tictactoe.backend.domain.match;

import be.kdg.ipj3.tictactoe.backend.domain.match.events.DrawEvent;
import be.kdg.ipj3.tictactoe.backend.domain.match.events.MovePlayedEvent;
import be.kdg.ipj3.tictactoe.backend.domain.match.events.WinnerDeclaredEvent;
import be.kdg.ipj3.tictactoe.backend.domain.match.exceptions.InvalidMoveException;
import be.kdg.ipj3.tictactoe.backend.domain.session.SessionId;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.assertj.core.api.Assertions.*;

public class MatchAiMoveUnitTest {

    private Match match;
    private SessionId player;

    @BeforeEach
    void setUp() {
        player = SessionId.create();

        match = new Match();
        match.startGame(List.of(player), MatchType.AI, "hard");

        // Force AI turn
        match._setCurrentPlayerForTest(null);
    }

    @Test
    void aiCanMakeAValidMove() {
        Symbol ai = match.getAiSymbol();

        match.makeAiMove(ai, 1, 1);

        assertThat(match.getBoard().getGrid()[1][1])
                .isEqualTo(ai.name());

        assertThat(match.getCurrentPlayer()).isEqualTo(player);

        assertThat(match.getDomainEvents())
                .hasAtLeastOneElementOfType(MovePlayedEvent.class);
    }

    @Test
    void aiCannotMoveIfNotItsTurn() {
        Symbol ai = match.getAiSymbol();

        match._setCurrentPlayerForTest(player);

        assertThatThrownBy(() ->
                match.makeAiMove(ai, 1, 1)
        ).isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("AI move not allowed");
    }

    @Test
    void aiWinningMoveProducesWinnerDeclaredEvent() {
        Symbol ai = match.getAiSymbol();

        // winning setup
        match.getBoard().makeMove(0, 0, ai);
        match.getBoard().makeMove(0, 1, ai);

        match._setCurrentPlayerForTest(null);

        match.makeAiMove(ai, 0, 2);

        assertThat(match.getIsOver()).isTrue();
        assertThat(match.getWinner()).isNull(); // AI has no sessionId

        assertThat(match.getDomainEvents())
                .hasAtLeastOneElementOfType(WinnerDeclaredEvent.class);
    }

    @Test
    void aiDrawMoveEmitsDrawEvent() {
        Symbol ai = match.getAiSymbol();
        Symbol human = ai == Symbol.X ? Symbol.O : Symbol.X;

        String[][] g = match.getBoard().getGrid();

        // Draw board except last move
        g[0][0] = ai.name(); g[0][1] = human.name(); g[0][2] = ai.name();
        g[1][0] = ai.name(); g[1][1] = human.name(); g[1][2] = human.name();
        g[2][0] = human.name(); g[2][1] = ai.name(); // (2,2) empty

        match._setCurrentPlayerForTest(null);

        match.makeAiMove(ai, 2, 2);

        assertThat(match.getIsDraw()).isTrue();

        assertThat(match.getDomainEvents())
                .hasAtLeastOneElementOfType(DrawEvent.class);
    }

    @Test
    void aiCannotMoveOnOccupiedCell() {
        Symbol ai = match.getAiSymbol();

        match.getBoard().makeMove(1,1, ai);

        match._setCurrentPlayerForTest(null);

        assertThatThrownBy(() ->
                match.makeAiMove(ai, 1, 1)
        ).isInstanceOf(InvalidMoveException.class);
    }
}