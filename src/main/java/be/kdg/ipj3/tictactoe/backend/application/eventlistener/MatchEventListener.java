package be.kdg.ipj3.tictactoe.backend.application.eventlistener;

import be.kdg.ipj3.messages.GameFinishedMessage;
import be.kdg.ipj3.messages.GameStartedMessage;
import be.kdg.ipj3.tictactoe.backend.application.AchievementEvaluator;
import be.kdg.ipj3.tictactoe.backend.application.SessionService;
import be.kdg.ipj3.tictactoe.backend.domain.UserId;
import be.kdg.ipj3.tictactoe.backend.domain.match.Match;
import be.kdg.ipj3.tictactoe.backend.domain.match.MatchType;
import be.kdg.ipj3.tictactoe.backend.domain.match.events.AbandonedEvent;
import be.kdg.ipj3.tictactoe.backend.domain.match.events.DrawEvent;
import be.kdg.ipj3.tictactoe.backend.domain.match.events.MatchStartedEvent;
import be.kdg.ipj3.tictactoe.backend.domain.match.events.WinnerDeclaredEvent;
import be.kdg.ipj3.tictactoe.backend.domain.session.Session;
import be.kdg.ipj3.tictactoe.backend.domain.session.SessionId;
import be.kdg.ipj3.tictactoe.backend.domain.session.SessionRepository;
import be.kdg.ipj3.tictactoe.backend.domain.session.events.SessionsCreatedEvent;
import be.kdg.ipj3.tictactoe.backend.infrastructure.config.commandlinerunners.ServiceRegistration;
import be.kdg.ipj3.tictactoe.backend.infrastructure.messaging.publisher.GameEventPublisher;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.util.List;
import java.util.UUID;

import be.kdg.ipj3.tictactoe.backend.domain.match.Match;
import be.kdg.ipj3.tictactoe.backend.domain.match.MatchId;
import be.kdg.ipj3.tictactoe.backend.domain.match.MatchRepository;

@Component
public class MatchEventListener {

    private final GameEventPublisher gameEventPublisher;
    private final SessionService sessionService;
    private final AchievementEvaluator achievementEvaluator;
    private final MatchRepository matchRepository;
    private static final Logger log = LoggerFactory.getLogger(MatchEventListener.class);

    public MatchEventListener(GameEventPublisher gameEventPublisher, SessionService sessionService, AchievementEvaluator achievementEvaluator, MatchRepository matchRepository) {
        this.gameEventPublisher = gameEventPublisher;
        this.sessionService = sessionService;
        this.achievementEvaluator = achievementEvaluator;
        this.matchRepository = matchRepository;
    }

    // region EventListeners

    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void handleMatchStarted(MatchStartedEvent event) {
        log.info("MatchStartedEvent received for Match ID: {}", event.getMatchId());

        List<GameStartedMessage.UserWrapper> users = event.getSessionIds().stream()
                .map(sessionId -> {
                    UUID userId = getUserId(sessionId);
                    return new GameStartedMessage.UserWrapper(
                            new GameStartedMessage.User(userId)
                    );
                })
                .toList();

        var specs = ServiceRegistration.getInitialGameSpecs();
        GameStartedMessage message = new GameStartedMessage(
                "game.started",
                event.getMatchId().id(),
                LocalDateTime.now(),
                new GameStartedMessage.Game(
                        ServiceRegistration.getGameId(),
                        specs.title(),
                        specs.categories()
                ),
                users
        );

        gameEventPublisher.publishGameStarted(message);
    }

    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void handleGameDraw(DrawEvent event) {
        log.info("DrawEvent received for Match ID: {}", event.getMatchId());

        List<UserId> userIdObjects = event.getSessionIds()
                .stream()
                .map(id -> sessionService.getSessionById(id).getUserId())
                .toList();

        List<UUID> userIds = userIdObjects.stream().map(UserId::id).toList();

        List<GameFinishedMessage.UserResult> results =
                userIds.stream()
                        .map(uid -> buildUserResult(uid, "draw"))
                        .toList();

        publishFinishedGame(event.getMatchId().id(), "game.draw", results);

        // Evaluate achievements for all players
        for (UserId userId : userIdObjects) {
            achievementEvaluator.evaluateAndPublishAchievements(userId, "draw");
        }
    }

    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void handleGameWin(WinnerDeclaredEvent event) {
        log.info("WinnerDeclaredEvent received for Match ID: {}", event.getMatchId());

        UUID winner = event.getWinnerSessionId() != null ? getUserId(event.getWinnerSessionId()) : null;
        UUID loser = event.getLoserSessionId() != null ? getUserId(event.getLoserSessionId()) : null;

        List<GameFinishedMessage.UserResult> results = List.of(
                buildUserResult(winner, "win"),
                buildUserResult(loser, "lose")
        );

        publishFinishedGame(event.getMatchId().id(), "game.finished", results);

        // Evaluate achievements for human players only
        if (winner != null) {
            achievementEvaluator.evaluateAndPublishAchievements(new UserId(winner), "win");
        }
        if (loser != null) {
            achievementEvaluator.evaluateAndPublishAchievements(new UserId(loser), "lose");
        }
    }

    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void handleGameAbandoned(AbandonedEvent event) {
        log.info("AbandonedEvent received for Match ID: {}", event.getMatchId());

        UUID winner = event.getWinner() != null ? getUserId(event.getWinner()) : null;
        UUID abandoned = event.getLoser() != null ? getUserId(event.getLoser()) : null;

        List<GameFinishedMessage.UserResult> results = List.of(
                buildUserResult(winner, "win"),
                buildUserResult(abandoned, "abandoned")
        );

        publishFinishedGame(event.getMatchId().id(), "game.finished", results);

        // Evaluate achievements for human players only
        if (winner != null) {
            achievementEvaluator.evaluateAndPublishAchievements(new UserId(winner), "win");
        }
        if (abandoned != null) {
            achievementEvaluator.evaluateAndPublishAchievements(new UserId(abandoned), "abandoned");
        }
    }

    // endregion

    // region Helpers

    private UUID getUserId(SessionId sessionId) {
        var session = sessionService.getSessionById(sessionId);

        return session != null ? session.getUserId().id() : null;
    }

    private GameFinishedMessage.UserResult buildUserResult(UUID userId, String result) {
        return new GameFinishedMessage.UserResult(
                new GameFinishedMessage.User(userId),
                result
        );
    }

    private void publishFinishedGame(UUID matchId, String routingKey, List<GameFinishedMessage.UserResult> results) {

        // Fetch match to get the actual start time
        Instant startTime = matchRepository.findById(new MatchId(matchId))
                .map(Match::getMatchStartedAt)
                .orElse(Instant.now().minusSeconds(120)); // Fallbackje

        GameFinishedMessage message = new GameFinishedMessage(
                routingKey,
                matchId,
                LocalDateTime.now(),
                buildGameInfo(),
                results,
                LocalDateTime.ofInstant(startTime, ZoneOffset.UTC),
                LocalDateTime.now()
        );

        gameEventPublisher.publishGameFinished(message);
    }

    private GameFinishedMessage.Game buildGameInfo() {
        var specs = ServiceRegistration.getInitialGameSpecs();
        return new GameFinishedMessage.Game(
                ServiceRegistration.getGameId(),
                specs.title(),
                specs.categories()
        );
    }

    // endregion
}
