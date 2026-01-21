package be.kdg.ipj3.tictactoe.backend.infrastructure.messaging.config;

import be.kdg.ipj3.tictactoe.backend.infrastructure.messaging.RabbitMQConstants;
import org.springframework.amqp.core.*;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import static be.kdg.ipj3.tictactoe.backend.infrastructure.messaging.RabbitMQConstants.GAME_EVENTS_EXCHANGE_NAME;
import static be.kdg.ipj3.tictactoe.backend.infrastructure.messaging.RabbitMQConstants.LOBBY_EVENTS_EXCHANGE_NAME;


@Configuration
public class RabbitMQTopology {

    // Exchanges

    @Bean
    TopicExchange achievementExchange() {
        return new TopicExchange(GAME_EVENTS_EXCHANGE_NAME);
    }

    @Bean
    TopicExchange lobbyExchange() {
        return new TopicExchange(LOBBY_EVENTS_EXCHANGE_NAME);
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
                .with("lobby.tictactoe.start-request");
    }

}
