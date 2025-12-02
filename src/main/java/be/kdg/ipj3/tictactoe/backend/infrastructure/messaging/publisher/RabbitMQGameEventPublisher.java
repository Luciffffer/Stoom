package be.kdg.ipj3.tictactoe.backend.infrastructure.messaging.publisher;

import be.kdg.ipj3.messages.GameFinishedMessage;
import be.kdg.ipj3.tictactoe.backend.domain.match.Match;
import be.kdg.ipj3.tictactoe.backend.infrastructure.messaging.RabbitMQConstants;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Component;


@Component
public class RabbitMQGameEventPublisher implements GameEventPublisher {
    private static final Logger log = LoggerFactory.getLogger(RabbitMQGameEventPublisher.class);
    private final RabbitTemplate rabbitTemplate;

    public RabbitMQGameEventPublisher(RabbitTemplate rabbitTemplate) {
        this.rabbitTemplate = rabbitTemplate;
    }

    @Override
    public void publishGameFinished(GameFinishedMessage message) {
        rabbitTemplate.convertAndSend(
            RabbitMQConstants.GAME_EVENTS_EXCHANGE_NAME, // exchange
            RabbitMQConstants.GAME_FINISHED_KEY, // routing key
            message
        );

        log.info("Published GameFinished event to RabbitMQ: {}", message);
    }
}
