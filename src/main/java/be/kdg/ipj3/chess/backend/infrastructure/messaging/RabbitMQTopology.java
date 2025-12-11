package be.kdg.ipj3.chess.backend.infrastructure.messaging;

import org.springframework.amqp.core.*;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class RabbitMQTopology {

    // Exchanges

    @Bean
    TopicExchange lobbyExchange() {
        return new TopicExchange(RabbitMQConstants.LOBBY_EVENTS_EXCHANGE_NAME);
    }

    // Queues

    @Bean
    Queue gameQueue() {
        return QueueBuilder.durable(RabbitMQConstants.GAME_QUEUE_NAME).build();
    }

    // Bindings

    @Bean
    Binding lobbyStartRequestBinding() {
        return BindingBuilder
                .bind(gameQueue())
                .to(lobbyExchange())
                .with("lobby.blitz-chess.start-request");
    }

}
