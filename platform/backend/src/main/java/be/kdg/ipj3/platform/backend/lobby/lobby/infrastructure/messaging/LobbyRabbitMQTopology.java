package be.kdg.ipj3.platform.backend.lobby.lobby.infrastructure.messaging;

import org.springframework.amqp.core.*;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class LobbyRabbitMQTopology {

    // Exchanges

    @Bean
    TopicExchange lobbyExchange() {
        return new TopicExchange(RabbitMQConstants.LOBBY_EVENTS_EXCHANGE_NAME);
    }

    @Bean
    TopicExchange gameExchange() {
        return new TopicExchange(RabbitMQConstants.GAME_EVENTS_EXCHANGE_NAME);
    }

    // Queues

    @Bean
    Queue lobbyQueue() {
        return QueueBuilder.durable(RabbitMQConstants.LOBBY_QUEUE_NAME).build();
    }

    // Bindings

    @Bean
    Binding matchCreationBinding() {
        return BindingBuilder.bind(lobbyQueue())
                .to(gameExchange())
                .with("match.created");
    }

    @Bean
    Binding matchCreationErrorBinding() {
        return BindingBuilder.bind(lobbyQueue())
                .to(gameExchange())
                .with("match.creation.error");
    }

    @Bean
    Binding matchFinishedBinding() {
        return BindingBuilder.bind(lobbyQueue())
                .to(gameExchange())
                .with("game.finished");
    }

    @Bean
    Binding matchIntegrityViolationBinding() {
        return BindingBuilder.bind(lobbyQueue())
                .to(gameExchange())
                .with("match.integrity.violation");
    }
}
