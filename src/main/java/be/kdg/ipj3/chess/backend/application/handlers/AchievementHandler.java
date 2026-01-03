package be.kdg.ipj3.chess.backend.application.handlers;

import be.kdg.ipj3.chess.backend.domain.achievement.AchievementId;
import be.kdg.ipj3.chess.backend.domain.match.Match;
import be.kdg.ipj3.chess.backend.domain.match.MatchRepository;
import be.kdg.ipj3.chess.backend.domain.match.TerminationReason;
import be.kdg.ipj3.chess.backend.domain.match.board.Color;
import be.kdg.ipj3.chess.backend.domain.match.board.Piece;
import be.kdg.ipj3.chess.backend.domain.match.events.MatchFinishedEvent;
import be.kdg.ipj3.chess.backend.domain.match.events.MoveMadeEvent;
import be.kdg.ipj3.chess.backend.domain.user.UserId;
import be.kdg.ipj3.chess.backend.infrastructure.messaging.publisher.AchievementPublisher;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

import java.time.Duration;

@Component
public class AchievementHandler {

    private static final Logger log = LoggerFactory.getLogger(AchievementHandler.class);
    private final AchievementPublisher achievementPublisher;

    private MatchRepository matches;
    private AchievementPublisher publisher;

    public AchievementHandler(
            final MatchRepository matches,
            final AchievementPublisher publisher,
            AchievementPublisher achievementPublisher) {
        this.matches = matches;
        this.publisher = publisher;
        this.achievementPublisher = achievementPublisher;
    }

    // --- Match Finished Achievements ---

    @Async
    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void onMatchFinished(MatchFinishedEvent event) {
        this.processEndGameAchievementsForUserId(event.getWhitePlayerData());
        this.processEndGameAchievementsForUserId(event.getBlackPlayerData());

        // Checkmate with pawn
        if (event.getResult().reason() == TerminationReason.CHECKMATE) {
            var winnerData = event.getResult().winner() == Color.WHITE ?
                    event.getWhitePlayerData() : event.getBlackPlayerData();

            if (winnerData.playerId() == null) return;

            if (event.getLastMove().getPieceMoved() == Piece.PieceType.PAWN) {
                achievementPublisher.publishAchievementUnlocked(
                        new AchievementId("the-disrespect"),
                        winnerData.playerId()
                );
            }
        }
    }

    private void processEndGameAchievementsForUserId(MatchFinishedEvent.PlayerData userData) {
        if (userData == null) return;

        var matchCount = matches.countMatchesByUserId(userData.playerId());

        if (matchCount == 1) {
            achievementPublisher.publishAchievementUnlocked(
                    new AchievementId("first-game"),
                    userData.playerId()
            );
        } else if (matchCount == 10) {
            achievementPublisher.publishAchievementUnlocked(
                    new AchievementId("10-games"),
                    userData.playerId()
            );
        } else if (matchCount == 20) {
            achievementPublisher.publishAchievementUnlocked(
                    new AchievementId("20-games"),
                    userData.playerId()
            );
        } else if (matchCount == 50) {
            achievementPublisher.publishAchievementUnlocked(
                    new AchievementId("50-games"),
                    userData.playerId()
            );
        }

        // Win a Blitz Chess game with less than 1 second remaining on your clock.
        if (userData.remainingTime().compareTo(Duration.ofSeconds(1)) < 0) {
            achievementPublisher.publishAchievementUnlocked(
                    new AchievementId("buzzer-beater"),
                    userData.playerId()
            );
        }

        // More than half of your initial time remaining in a Blitz Chess game.
        if (userData.remainingTime().compareTo(Match.BLITZ_TIME_CONTROL.dividedBy(2)) > 0) {
            achievementPublisher.publishAchievementUnlocked(
                    new AchievementId("the-berserker"),
                    userData.playerId()
            );
        }
    }

    // --- Move Made Achievements ---

    @Async
    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void onMoveMade(MoveMadeEvent event) {
        if (event.getPlayerId() == null) return;

        if (event.getMoveRecord().isEnPassant()) {
            achievementPublisher.publishAchievementUnlocked(
                    new AchievementId("en-passant"),
                    event.getPlayerId()
            );
        }

        if (event.getMoveRecord().getPromotionPiece() != null &&
            event.getMoveRecord().getPromotionPiece() != Piece.PieceType.QUEEN) {
            achievementPublisher.publishAchievementUnlocked(
                    new AchievementId("promotion-commotion"),
                    event.getPlayerId()
            );
        }
    }

}
