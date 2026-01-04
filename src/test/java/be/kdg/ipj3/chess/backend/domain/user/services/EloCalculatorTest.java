package be.kdg.ipj3.chess.backend.domain.user.services;

import be.kdg.ipj3.chess.backend.domain.match.MatchResult;
import be.kdg.ipj3.chess.backend.domain.match.TerminationReason;
import be.kdg.ipj3.chess.backend.domain.match.board.Color;
import be.kdg.ipj3.chess.backend.domain.user.User;
import be.kdg.ipj3.chess.backend.domain.user.UserId;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

class EloCalculatorTest {

    private EloCalculator eloCalculator;

    @BeforeEach
    void setUp() {
        eloCalculator = new EloCalculator();
    }

    @Test
    void shouldIncreaseWinnerElo_whenLowerRatedPlayerWins() {
        User whitePlayer = createUser(1200);
        User blackPlayer = createUser(1400);
        MatchResult result = MatchResult.winner(Color.WHITE, TerminationReason.CHECKMATE);

        var eloUpdates = eloCalculator.updateRatings(whitePlayer, 50, blackPlayer, 50, result);

        assertTrue(eloUpdates.newWhiteRating() > 1200, "Winner should gain Elo");
        assertTrue(eloUpdates.newBlackRating() < 1400, "Loser should lose Elo");
    }

    @Test
    void shouldDecreaseWinnerElo_whenHigherRatedPlayerWins() {
        User whitePlayer = createUser(1600);
        User blackPlayer = createUser(1200);
        MatchResult result = MatchResult.winner(Color.WHITE, TerminationReason.CHECKMATE);

        var eloUpdates = eloCalculator.updateRatings(whitePlayer, 50, blackPlayer, 50, result);

        assertTrue(eloUpdates.newWhiteRating() > 1600, "Winner should still gain Elo");
        assertTrue(eloUpdates.newBlackRating() < 1200, "Loser should lose Elo");
        int whiteGain = eloUpdates.newWhiteRating() - 1600;
        assertTrue(whiteGain < 10, "Higher rated winner should gain less Elo");
    }

    @Test
    void shouldSplitEloEvenly_onDraw() {
        User whitePlayer = createUser(1300);
        User blackPlayer = createUser(1300);
        MatchResult result = MatchResult.draw(TerminationReason.STALEMATE);

        var eloUpdates = eloCalculator.updateRatings(whitePlayer, 50, blackPlayer, 50, result);

        assertEquals(1300, eloUpdates.newWhiteRating(), "Equal players should stay equal on draw");
        assertEquals(1300, eloUpdates.newBlackRating(), "Equal players should stay equal on draw");
    }

    @Test
    void shouldAdjustElo_onDrawBetweenUnequalPlayers() {
        User whitePlayer = createUser(1500);
        User blackPlayer = createUser(1700);
        MatchResult result = MatchResult.draw(TerminationReason.STALEMATE);

        var eloUpdates = eloCalculator.updateRatings(whitePlayer, 50, blackPlayer, 50, result);

        assertTrue(eloUpdates.newWhiteRating() > 1500, "Weaker player should gain Elo on draw");
        assertTrue(eloUpdates.newBlackRating() < 1700, "Stronger player should lose Elo on draw");
    }

    @Test
    void shouldUseHigherKFactor_forProvisionalPlayers() {
        User whitePlayer = createUser(1200);
        User blackPlayer = createUser(1200);
        MatchResult result = MatchResult.winner(Color.WHITE, TerminationReason.CHECKMATE);

        var eloUpdates = eloCalculator.updateRatings(whitePlayer, 10, blackPlayer, 10, result);
        int provisionalGain = eloUpdates.newWhiteRating() - 1200;

        User whitePlayer2 = createUser(1200);
        User blackPlayer2 = createUser(1200);
        var eloUpdatesNew = eloCalculator.updateRatings(whitePlayer2, 50, blackPlayer2, 50, result);
        int establishedGain = eloUpdatesNew.newWhiteRating() - 1200;

        assertTrue(provisionalGain > establishedGain,
                "Provisional player should gain more Elo (K=40 vs K=20)");
    }

    @Test
    void shouldCalculateCorrectExpectedScore() {
        User equalPlayer1 = createUser(1500);
        User equalPlayer2 = createUser(1500);

        User strongPlayer = createUser(1900);
        User weakPlayer = createUser(1100);
        MatchResult draw = MatchResult.draw(TerminationReason.STALEMATE);

        var eloUpdates = eloCalculator.updateRatings(equalPlayer1, 50, equalPlayer2, 50, draw);
        assertEquals(1500, eloUpdates.newWhiteRating(), "Equal players drawing should have 0 change");

        var eloUpdatesNew = eloCalculator.updateRatings(strongPlayer, 50, weakPlayer, 50, draw);
        assertTrue(eloUpdatesNew.newWhiteRating() < 1900, "Strong player should lose Elo on draw vs weak");
        assertTrue(eloUpdatesNew.newBlackRating() > 1100, "Weak player should gain Elo on draw vs strong");
    }

    @Test
    void shouldHandleBlackWinner() {
        User whitePlayer = createUser(1400);
        User blackPlayer = createUser(1400);
        MatchResult result = MatchResult.winner(Color.BLACK, TerminationReason.CHECKMATE);

        var eloUpdates = eloCalculator.updateRatings(whitePlayer, 50, blackPlayer, 50, result);

        assertTrue(eloUpdates.newWhiteRating() < 1400);
        assertTrue(eloUpdates.newBlackRating() > 1400);
    }

    private User createUser(int elo) {
        User user = new User(
                new UserId(UUID.randomUUID()),
                "TestUser",
                null
        );
        user.applyNewElo(elo);
        return user;
    }

}