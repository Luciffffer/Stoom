package be.kdg.ipj3.chess.backend.application.handlers;

import be.kdg.ipj3.chess.backend.domain.achievement.AchievementId;
import be.kdg.ipj3.chess.backend.domain.match.*;
import be.kdg.ipj3.chess.backend.domain.match.board.Color;
import be.kdg.ipj3.chess.backend.domain.match.board.Piece;
import be.kdg.ipj3.chess.backend.domain.match.events.MatchFinishedEvent;
import be.kdg.ipj3.chess.backend.domain.match.events.MoveMadeEvent;
import be.kdg.ipj3.chess.backend.domain.user.UserId;
import be.kdg.ipj3.chess.backend.infrastructure.messaging.publisher.AchievementPublisher;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Captor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.Duration;
import java.time.Instant;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;
import static org.mockito.Mockito.mock;

@ExtendWith(MockitoExtension.class)
class AchievementHandlerTest {

    @Mock
    private MatchRepository matchRepository;

    @Mock
    private AchievementPublisher achievementPublisher;

    @InjectMocks
    private AchievementHandler achievementHandler;

    @Captor
    private ArgumentCaptor<AchievementId> achievementIdCaptor;

    @Captor
    private ArgumentCaptor<UserId> playerIdCaptor;

    private UUID whitePlayerId;
    private UUID blackPlayerId;

    @BeforeEach
    void setUp() {
        whitePlayerId = UUID.randomUUID();
        blackPlayerId = UUID.randomUUID();
    }

    // --- Match Finished Tests ---

    @Test
    void shouldUnlockFirstGameAchievement_whenPlayerCompletesFirstMatch() {
        var whiteUserId = new UserId(whitePlayerId);

        var event = createMatchFinishedEvent(
                whiteUserId,
                new UserId(blackPlayerId),
                TerminationReason.CHECKMATE,
                Color.WHITE,
                Piece.PieceType.QUEEN,
                Duration.ofMinutes(3)
        );
        when(matchRepository.countMatchesByUserId(whiteUserId)).thenReturn(1L);

        achievementHandler.onMatchFinished(event);

        verify(achievementPublisher).publishAchievementUnlocked(
                new AchievementId("first-game"),
                whiteUserId
        );
    }

    @Test
    void shouldUnlock10GamesAchievement_whenPlayerCompletes10Matches() {
        var whiteUserId = new UserId(whitePlayerId);

        var event = createMatchFinishedEvent(
                whiteUserId,
                new UserId(blackPlayerId),
                TerminationReason.CHECKMATE,
                Color.WHITE,
                Piece.PieceType.QUEEN,
                Duration.ofMinutes(3)
        );
        when(matchRepository.countMatchesByUserId(whiteUserId)).thenReturn(10L);

        achievementHandler.onMatchFinished(event);

        verify(achievementPublisher).publishAchievementUnlocked(
                new AchievementId("10-games"),
                whiteUserId
        );
    }

    @Test
    void shouldUnlock20GamesAchievement_whenPlayerCompletes20Matches() {
        var blackUserId = new UserId(blackPlayerId);
        var whiteUserId = new UserId(whitePlayerId);

        var event = createMatchFinishedEvent(
                whiteUserId,
                blackUserId,
                TerminationReason.CHECKMATE,
                Color.WHITE,
                Piece.PieceType.QUEEN,
                Duration.ofMinutes(3)
        );

        when(matchRepository.countMatchesByUserId(whiteUserId)).thenReturn(5L);
        when(matchRepository.countMatchesByUserId(blackUserId)).thenReturn(20L);

        achievementHandler.onMatchFinished(event);

        verify(achievementPublisher).publishAchievementUnlocked(
                new AchievementId("20-games"),
                blackUserId
        );
    }

    @Test
    void shouldUnlock50GamesAchievement_whenPlayerCompletes50Matches() {
        var whiteUserId = new UserId(whitePlayerId);

        var event = createMatchFinishedEvent(
                whiteUserId,
                new UserId(blackPlayerId),
                TerminationReason.CHECKMATE,
                Color.WHITE,
                Piece.PieceType.QUEEN,
                Duration.ofMinutes(3)
        );
        when(matchRepository.countMatchesByUserId(whiteUserId)).thenReturn(50L);

        achievementHandler.onMatchFinished(event);

        verify(achievementPublisher).publishAchievementUnlocked(
                new AchievementId("50-games"),
                whiteUserId
        );
    }

    @Test
    void shouldUnlockBuzzerBeaterAchievement_whenWinningWithLessThan1SecondRemaining() {
        var whiteUserId = new UserId(whitePlayerId);

        var event = createMatchFinishedEvent(
                whiteUserId,
                new UserId(blackPlayerId),
                TerminationReason.CHECKMATE,
                Color.WHITE,
                Piece.PieceType.QUEEN,
                Duration.ofMillis(500)
        );
        when(matchRepository.countMatchesByUserId(whiteUserId)).thenReturn(5L);

        achievementHandler.onMatchFinished(event);

        verify(achievementPublisher).publishAchievementUnlocked(
                new AchievementId("buzzer-beater"),
                whiteUserId
        );
    }

    @Test
    void shouldUnlockBerserkerAchievement_whenWinningWithMoreThanHalfTimeRemaining() {
        var whiteUserId = new UserId(this.whitePlayerId);
        Duration moreThanHalf = Match.BLITZ_TIME_CONTROL.dividedBy(2).plusSeconds(10);

        var event = createMatchFinishedEvent(
                whiteUserId,
                new UserId(blackPlayerId),
                TerminationReason.CHECKMATE,
                Color.WHITE,
                Piece.PieceType.QUEEN,
                moreThanHalf
        );
        when(matchRepository.countMatchesByUserId(whiteUserId)).thenReturn(3L);

        achievementHandler.onMatchFinished(event);

        verify(achievementPublisher).publishAchievementUnlocked(
                new AchievementId("the-berserker"),
                whiteUserId
        );
    }

    @Test
    void shouldUnlockDisrespectAchievement_whenCheckmateWithPawn() {
        var whiteUserId = new UserId(this.whitePlayerId);

        var event = createMatchFinishedEvent(
                whiteUserId,
                new UserId(blackPlayerId),
                TerminationReason.CHECKMATE,
                Color.WHITE,
                Piece.PieceType.PAWN,
                Duration.ofMinutes(2)
        );
        when(matchRepository.countMatchesByUserId(whiteUserId)).thenReturn(7L);

        achievementHandler.onMatchFinished(event);

        verify(achievementPublisher).publishAchievementUnlocked(
                new AchievementId("the-disrespect"),
                whiteUserId
        );
    }

    @Test
    void shouldNotUnlockDisrespectAchievement_whenCheckmateNotWithPawn() {
        var whitePlayerId = new UserId(this.whitePlayerId);

        var event = createMatchFinishedEvent(
                whitePlayerId,
                new UserId(blackPlayerId),
                TerminationReason.CHECKMATE,
                Color.WHITE,
                Piece.PieceType.QUEEN,
                Duration.ofMinutes(2)
        );
        when(matchRepository.countMatchesByUserId(whitePlayerId)).thenReturn(7L);

        achievementHandler.onMatchFinished(event);

        verify(achievementPublisher, never()).publishAchievementUnlocked(
                eq(new AchievementId("the-disrespect")),
                any()
        );
    }

    @Test
    void shouldHandleBlackWinner_forDisrespectAchievement() {
        var whitePlayerId = new UserId(this.whitePlayerId);
        var blackPlayerId = new UserId(this.blackPlayerId);

        var event = createMatchFinishedEvent(
                whitePlayerId,
                blackPlayerId,
                TerminationReason.CHECKMATE,
                Color.BLACK,
                Piece.PieceType.PAWN,
                Duration.ofMinutes(2)
        );

        when(matchRepository.countMatchesByUserId(whitePlayerId)).thenReturn(7L);
        when(matchRepository.countMatchesByUserId(blackPlayerId)).thenReturn(3L);

        achievementHandler.onMatchFinished(event);

        verify(achievementPublisher).publishAchievementUnlocked(
                new AchievementId("the-disrespect"),
                blackPlayerId
        );
    }

    @Test
    void shouldHandleNullPlayerData_gracefully() {
        var event = createMatchFinishedEventWithNullPlayer(TerminationReason.RESIGNATION);

        achievementHandler.onMatchFinished(event);

        verify(achievementPublisher, never()).publishAchievementUnlocked(any(), any());
    }

    // --- Move Made Tests ---

    @Test
    void shouldUnlockEnPassantAchievement_whenEnPassantMove() {
        var whitePlayerId = new UserId(this.whitePlayerId);
        var moveRecord = mock(MoveRecord.class);

        when(moveRecord.isEnPassant()).thenReturn(true);

        var event = new MoveMadeEvent(MatchId.create(), moveRecord, whitePlayerId);

        achievementHandler.onMoveMade(event);

        verify(achievementPublisher).publishAchievementUnlocked(
                new AchievementId("en-passant"),
                whitePlayerId
        );
    }

    @Test
    void shouldUnlockPromotionCommotionAchievement_whenPromotingToNonQueen() {
        var whitePlayerId = new UserId(this.whitePlayerId);
        var moveRecord = mock(MoveRecord.class);

        when(moveRecord.isEnPassant()).thenReturn(false);
        when(moveRecord.getPromotionPiece()).thenReturn(Piece.PieceType.KNIGHT);

        var event = new MoveMadeEvent(MatchId.create(), moveRecord, whitePlayerId);

        achievementHandler.onMoveMade(event);

        verify(achievementPublisher).publishAchievementUnlocked(
                new AchievementId("promotion-commotion"),
                whitePlayerId
        );
    }

    @Test
    void shouldNotUnlockPromotionCommotionAchievement_whenPromotingToQueen() {
        var whitePlayerId = new UserId(this.whitePlayerId);
        var moveRecord = mock(MoveRecord.class);

        when(moveRecord.isEnPassant()).thenReturn(false);
        when(moveRecord.getPromotionPiece()).thenReturn(Piece.PieceType.QUEEN);

        var event = new MoveMadeEvent(MatchId.create(), moveRecord, whitePlayerId);

        achievementHandler.onMoveMade(event);

        verify(achievementPublisher, never()).publishAchievementUnlocked(
                eq(new AchievementId("promotion-commotion")),
                any()
        );
    }

    @Test
    void shouldHandleNullPlayerId_inMoveMadeEvent() {
        var moveRecord = mock(MoveRecord.class);
        var event = new MoveMadeEvent(MatchId.create(), moveRecord, null);

        achievementHandler.onMoveMade(event);

        verify(achievementPublisher, never()).publishAchievementUnlocked(any(), any());
    }

    @Test
    void shouldHandleMultipleAchievements_inSingleMatch() {
        var whitePlayerId = new UserId(this.whitePlayerId);
        var blackPlayerId = new UserId(this.blackPlayerId);

        var event = createMatchFinishedEvent(
                whitePlayerId,
                blackPlayerId,
                TerminationReason.CHECKMATE,
                Color.WHITE,
                Piece.PieceType.PAWN,
                Duration.ofMillis(800)
        );

        when(matchRepository.countMatchesByUserId(whitePlayerId)).thenReturn(10L);

        achievementHandler.onMatchFinished(event);

        verify(achievementPublisher, atLeastOnce()).publishAchievementUnlocked(
                achievementIdCaptor.capture(),
                playerIdCaptor.capture()
        );

        var achievementIds = achievementIdCaptor.getAllValues();
        assertThat(achievementIds).contains(
                new AchievementId("10-games"),
                new AchievementId("buzzer-beater"),
                new AchievementId("the-disrespect")
        );
    }

    // --- Helper Methods ---

    private MatchFinishedEvent createMatchFinishedEvent(
            UserId whitePlayerId,
            UserId blackPlayerId,
            TerminationReason reason,
            Color winner,
            Piece.PieceType lastMovePiece,
            Duration whiteRemainingTime
    ) {
        var whiteData = new MatchFinishedEvent.PlayerData(whitePlayerId, whiteRemainingTime);
        var blackData = new MatchFinishedEvent.PlayerData(blackPlayerId, Duration.ofMinutes(2));
        var result = new MatchResult(winner, reason);
        var lastMove = mock(MoveRecord.class);
        when(lastMove.getPieceMoved()).thenReturn(lastMovePiece);

        return new MatchFinishedEvent(
                MatchId.create(),
                result,
                "rnbqkbnr/pppppppp/8/8/8/8/PPPPPPPP/RNBQKBNR w KQkq - 0 1",
                Instant.now().minusSeconds(180),
                Instant.now(),
                whiteData,
                blackData,
                lastMove
        );
    }

    private MatchFinishedEvent createMatchFinishedEventWithNullPlayer(TerminationReason reason) {
        var result = new MatchResult(Color.WHITE, reason);
        var lastMove = mock(MoveRecord.class);
        return new MatchFinishedEvent(
                MatchId.create(),
                result,
                "rnbqkbnr/pppppppp/8/8/8/8/PPPPPPPP/RNBQKBNR w KQkq - 0 1",
                Instant.now().minusSeconds(180),
                Instant.now(),
                null,
                null,
                lastMove
        );
    }

}