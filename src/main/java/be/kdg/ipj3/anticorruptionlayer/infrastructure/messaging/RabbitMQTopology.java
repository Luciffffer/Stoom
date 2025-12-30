package be.kdg.ipj3.anticorruptionlayer.infrastructure.messaging;

import org.springframework.amqp.core.*;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class RabbitMQTopology {

    @Value("${service.platform.registration.gameId}")
    private String gameId;

    // Exchanges

    @Bean
    TopicExchange lobbyExchange() {
        return new TopicExchange(RabbitMQConstants.LOBBY_EVENTS_EXCHANGE_NAME);
    }

    @Bean
    TopicExchange gameExchange() {
        return new TopicExchange(RabbitMQConstants.GAME_EXCHANGE_NAME);
    }

    @Bean
    TopicExchange gameEventsExchange() {
        return new TopicExchange(RabbitMQConstants.GAME_EVENTS_EXCHANGE_NAME);
    }

    // Queues

    @Bean
    Queue gameQueue() {
        return QueueBuilder.durable(RabbitMQConstants.GAME_QUEUE_NAME).build();
    }

    @Bean
    Queue aclQueue() {
        return QueueBuilder.durable(RabbitMQConstants.ACL_QUEUE).build();
    }

    // Bindings

    @Bean
    Binding lobbyStartRequestBinding() {
        return BindingBuilder
                .bind(gameQueue())
                .to(lobbyExchange())
                .with(String.format("lobby.%s.start-request", gameId));
    }

    @Bean
    Binding gameRegisteredBinding() {
        return BindingBuilder
                .bind(aclQueue())
                .to(gameExchange())
                .with(RabbitMQConstants.GAME_REGISTERED);
    }

}
