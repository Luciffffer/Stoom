package be.kdg.ipj3.chess.backend.domain.user.services;

import be.kdg.ipj3.chess.backend.domain.match.MatchResult;
import be.kdg.ipj3.chess.backend.domain.match.board.Color;
import be.kdg.ipj3.chess.backend.domain.user.User;
import org.springframework.stereotype.Service;

@Service
public class EloCalculator {

    // Dynamic K-Factor based on number of games played
    private static final int K_FACTOR_PROVISIONAL = 40;
    private static final int K_FACTOR_ESTABLISHED = 20;
    private static final int PROVISIONAL_GAMES_THRESHOLD = 30;

    public record EloUpdate(int newWhiteRating, int newBlackRating) {}

    public EloUpdate updateRatings(
            User whitePlayer,
            long whiteMatchesPlayed,
            User blackPlayer,
            long blackMatchesPlayed,
            MatchResult matchResult
    ) {
        double scoreWhite;
        double scoreBlack;

        if (matchResult.isDraw()) {
            scoreWhite = 0.5;
            scoreBlack = 0.5;
        } else if (matchResult.winner() == Color.WHITE) {
            scoreWhite = 1.0;
            scoreBlack = 0.0;
        } else {
            scoreWhite = 0.0;
            scoreBlack = 1.0;
        }

        double expectedWhite = calculateExpectedScore(whitePlayer.getElo(), blackPlayer.getElo());
        double expectedBlack = calculateExpectedScore(blackPlayer.getElo(), whitePlayer.getElo());

        int kWhite = whiteMatchesPlayed < PROVISIONAL_GAMES_THRESHOLD ? K_FACTOR_PROVISIONAL : K_FACTOR_ESTABLISHED;
        int kBlack = blackMatchesPlayed < PROVISIONAL_GAMES_THRESHOLD ? K_FACTOR_PROVISIONAL : K_FACTOR_ESTABLISHED;

        int newRatingWhite = calculateNewRating(whitePlayer.getElo(), expectedWhite, scoreWhite, kWhite);
        int newRatingBlack = calculateNewRating(blackPlayer.getElo(), expectedBlack, scoreBlack, kBlack);

        return new EloUpdate(newRatingWhite, newRatingBlack);
    }

    private double calculateExpectedScore(int ratingA, int ratingB) {
        return 1.0 / (1.0 + Math.pow(10, (double) (ratingB - ratingA) / 400));
    }

    private int calculateNewRating(int currentRating, double expectedScore, double actualScore, int kFactor) {
        double change = kFactor * (actualScore - expectedScore);
        return (int) Math.round(currentRating + change);
    }

}
