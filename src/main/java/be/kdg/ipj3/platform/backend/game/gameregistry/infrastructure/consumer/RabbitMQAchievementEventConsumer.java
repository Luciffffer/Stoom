package be.kdg.ipj3.platform.backend.game.gameregistry.infrastructure.consumer;

import be.kdg.ipj3.messages.AchievementUnlockedMessage;
import be.kdg.ipj3.platform.backend.game.gameregistry.application.achievement.AchievementEventHandler;
import be.kdg.ipj3.platform.backend.game.gameregistry.infrastructure.messaging.RabbitMQConstants;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.amqp.rabbit.annotation.Exchange;
import org.springframework.amqp.rabbit.annotation.Queue;
import org.springframework.amqp.rabbit.annotation.QueueBinding;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.messaging.handler.annotation.Header;
import org.springframework.stereotype.Component;

import java.util.Map;
import java.util.function.Consumer;

@Component
public class RabbitMQAchievementEventConsumer {

    private static final Logger log = LogManager.getLogger(RabbitMQAchievementEventConsumer.class);

    private final AchievementEventHandler achievementEventHandler;

    public RabbitMQAchievementEventConsumer(AchievementEventHandler achievementEventHandler) {
        this.achievementEventHandler = achievementEventHandler;
    }

    @RabbitListener(bindings = @QueueBinding(
            value = @Queue(value = RabbitMQConstants.ACHIEVEMENTS_QUEUE),
            exchange = @Exchange(value = RabbitMQConstants.ACHIEVEMENT_EVENTS_EXCHANGE_NAME, type = "topic"),
            key = RabbitMQConstants.ACHIEVEMENT_UNLOCKED
    ))
    public void onAchievementUnlockedEventReceived(AchievementUnlockedMessage message, @Header("amqp_receivedRoutingKey") String routingKey) {

        log.info("RabbitMQ: Received a message on queue {} with routing key {}: {}",
                RabbitMQConstants.ACHIEVEMENTS_QUEUE,
                routingKey,
                message
        );

       achievementEventHandler.handleAchievementUnlocked(message);
    }

}