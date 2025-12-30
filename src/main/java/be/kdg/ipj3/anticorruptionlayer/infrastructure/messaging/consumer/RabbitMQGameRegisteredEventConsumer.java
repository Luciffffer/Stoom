package be.kdg.ipj3.anticorruptionlayer.infrastructure.messaging.consumer;

import be.kdg.ipj3.anticorruptionlayer.application.messaging.GameRegisteredEventHandler;
import be.kdg.ipj3.anticorruptionlayer.domain.gameregistration.Achievement;
import be.kdg.ipj3.anticorruptionlayer.domain.gameregistration.AchievementId;
import be.kdg.ipj3.anticorruptionlayer.domain.gameregistration.GameRegistrationId;
import be.kdg.ipj3.anticorruptionlayer.infrastructure.messaging.RabbitMQConstants;
import be.kdg.ipj3.anticorruptionlayer.infrastructure.messaging.messages.GameRegisteredMessage;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.amqp.rabbit.annotation.Exchange;
import org.springframework.amqp.rabbit.annotation.Queue;
import org.springframework.amqp.rabbit.annotation.QueueBinding;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.messaging.handler.annotation.Header;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class RabbitMQGameRegisteredEventConsumer {

    private static final Logger log = LogManager.getLogger(RabbitMQGameRegisteredEventConsumer.class);
    private final GameRegisteredEventHandler gameRegisteredEventHandler;

    @Value("${service.platform.registration.baseUrl}")
    private String baseUrl;

    public RabbitMQGameRegisteredEventConsumer(GameRegisteredEventHandler gameRegisteredEventHandler) {
        this.gameRegisteredEventHandler = gameRegisteredEventHandler;
    }

    @RabbitListener(bindings = @QueueBinding(
            value = @Queue(value = RabbitMQConstants.ACL_QUEUE),
            exchange = @Exchange(value = RabbitMQConstants.GAME_EXCHANGE_NAME, type = "topic"),
            key = RabbitMQConstants.GAME_REGISTERED
    ))
    public void onGameRegisteredEventReceived(GameRegisteredMessage message, @Header("amqp_receivedRoutingKey") String routingKey) {
        log.info("RabbitMQ: Received a message on queue {} with routing key {}: {}",
                RabbitMQConstants.ACL_QUEUE,
                routingKey,
                message
        );

        if (message.registrationId() == null || message.availableAchievements() == null) {
            log.error("Received incomplete or invalid data from message broker for game registration. Incompatible data identified.");
            return;
        }

        List<Achievement> achievements = message.availableAchievements().stream()
                .map(dto -> new Achievement(
                        new AchievementId(dto.code()),
                        formatAchievementName(dto.code()),
                        dto.description(),
                        baseUrl + "/default-achievement.png"
                ))
                .toList();

        gameRegisteredEventHandler.handleGameRegistered(
                new GameRegistrationId(message.registrationId()),
                message.timestamp(),
                message.pictureUrl(),
                achievements
        );
    }

    private static String formatAchievementName(String code) {
        String rawCode = code.replace("_", " ").toLowerCase();
        return rawCode.substring(0, 1).toUpperCase() + rawCode.substring(1);
    }
}