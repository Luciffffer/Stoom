package be.kdg.ipj3.platform.backend.game.gameregistry.infrastructure.messaging.publisher;

import be.kdg.ipj3.messages.GamePageVisitMessage;
import be.kdg.ipj3.messages.PaymentMadeMessage;
import be.kdg.ipj3.platform.backend.game.api.GameId;
import be.kdg.ipj3.platform.backend.game.gameregistry.domain.game.Category;
import be.kdg.ipj3.platform.backend.game.gameregistry.domain.game.Game;
import be.kdg.ipj3.platform.backend.game.gameregistry.domain.game.GameRepository;
import be.kdg.ipj3.platform.backend.game.gameregistry.infrastructure.messaging.RabbitMQConstants;
import be.kdg.ipj3.platform.backend.user.api.UserId;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;

@Component
public class AnalyticsEventPublisher {

    private static final Logger log = LoggerFactory.getLogger(AnalyticsEventPublisher.class);

    private final RabbitTemplate rabbitTemplate;
    private final GameRepository gameRepository;

    public AnalyticsEventPublisher(RabbitTemplate rabbitTemplate, GameRepository gameRepository) {
        this.rabbitTemplate = rabbitTemplate;
        this.gameRepository = gameRepository;
    }

    public void publishGamePageVisit(UserId userId, GameId gameId) {
        if (userId == null) {
            log.debug("Skipping gamepage.visit event for anonymous user");
            return;
        }

        Game game = gameRepository.findById(gameId).orElse(null);
        if (game == null) {
            log.warn("Game not found for gameId: {}", gameId);
            return;
        }

        var message = new GamePageVisitMessage(
                "gamepage.visit",
                LocalDateTime.now(),
                new GamePageVisitMessage.User(userId.id()),
                new GamePageVisitMessage.Game(
                        gameId.value(),
                        game.getGameInformation().title(),
                        game.getGameInformation().categories().stream()
                                .map(Category::name)
                                .toList()
                )
        );

        rabbitTemplate.convertAndSend(
                RabbitMQConstants.PLATFORM_EVENTS_EXCHANGE_NAME,
                "platform.gamepage.visit",
                message
        );

        log.info("Published gamepage.visit event for user {} and game {}", userId.id(), gameId.value());
    }

    public void publishPaymentMade(UserId userId, GameId gameId, double amount) {
        if (userId == null) {
            log.warn("Cannot publish payment.made event without userId");
            return;
        }

        Game game = gameRepository.findById(gameId).orElse(null);
        if (game == null) {
            log.warn("Game not found for gameId: {}", gameId);
            return;
        }

        var message = new PaymentMadeMessage(
                "payment.made",
                LocalDateTime.now(),
                new PaymentMadeMessage.User(userId.id()),
                new PaymentMadeMessage.Game(
                        gameId.value(),
                        game.getGameInformation().title(),
                        game.getGameInformation().categories().stream()
                                .map(Category::name)
                                .toList()
                ),
                amount
        );

        rabbitTemplate.convertAndSend(
                RabbitMQConstants.PLATFORM_EVENTS_EXCHANGE_NAME,
                "platform.payment",
                message
        );

        log.info("Published payment.made event for user {} and game {} with amount {}", userId.id(), gameId.value(), amount);
    }
}

