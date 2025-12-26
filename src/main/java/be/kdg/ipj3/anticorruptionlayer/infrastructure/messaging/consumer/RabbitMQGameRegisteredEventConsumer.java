package be.kdg.ipj3.anticorruptionlayer.infrastructure.messaging.consumer;

import be.kdg.ipj3.anticorruptionlayer.infrastructure.messaging.GameRegisteredEventHandler;
import be.kdg.ipj3.anticorruptionlayer.infrastructure.messaging.RabbitMQConstants;
import be.kdg.ipj3.anticorruptionlayer.infrastructure.messaging.messages.GameRegisteredMessage;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.amqp.rabbit.annotation.Exchange;
import org.springframework.amqp.rabbit.annotation.Queue;
import org.springframework.amqp.rabbit.annotation.QueueBinding;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.messaging.handler.annotation.Header;
import org.springframework.stereotype.Component;

@Component
public class RabbitMQGameRegisteredEventConsumer {

    private static final Logger log = LogManager.getLogger(RabbitMQGameRegisteredEventConsumer.class);
    private final GameRegisteredEventHandler gameRegisteredEventHandler;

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

        gameRegisteredEventHandler.handleGameRegistered(message);
    }
}