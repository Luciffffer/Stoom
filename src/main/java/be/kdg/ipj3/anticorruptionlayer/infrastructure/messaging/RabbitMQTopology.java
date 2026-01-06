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
    Queue gameRegisteredQueue() {
        return QueueBuilder.durable(RabbitMQConstants.GAME_REGISTERED_QUEUE).build();
    }

    @Bean
    Queue gameCreatedQueue() {
        return QueueBuilder.durable(RabbitMQConstants.GAME_CREATED_QUEUE).build();
    }

    @Bean
    Queue gameUpdatedQueue() {
        return QueueBuilder.durable(RabbitMQConstants.GAME_UPDATED_QUEUE).build();
    }

    @Bean
    Queue gameMoveMadeQueue() {
        return QueueBuilder.durable(RabbitMQConstants.GAME_MOVE_MADE_QUEUE).build();
    }

    @Bean
    Queue gameEndedQueue() {
        return QueueBuilder.durable(RabbitMQConstants.GAME_ENDED_QUEUE).build();
    }

    @Bean
    Queue achievementAcquiredQueue() {
        return QueueBuilder.durable(RabbitMQConstants.ACHIEVEMENT_ACQUIRED_QUEUE).build();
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
                .bind(gameRegisteredQueue())
                .to(gameExchange())
                .with(RabbitMQConstants.GAME_REGISTERED);
    }

    @Bean
    Binding gameCreatedBinding() {
        return BindingBuilder
                .bind(gameCreatedQueue())
                .to(gameExchange())
                .with(RabbitMQConstants.GAME_CREATED);
    }

    @Bean
    Binding gameUpdatedBinding() {
        return BindingBuilder
                .bind(gameUpdatedQueue())
                .to(gameExchange())
                .with(RabbitMQConstants.GAME_UPDATED);
    }

    @Bean
    Binding gameMoveMadeBinding() {
        return BindingBuilder
                .bind(gameMoveMadeQueue())
                .to(gameExchange())
                .with(RabbitMQConstants.GAME_MOVE_MADE);
    }

    @Bean
    Binding gameEndedBinding() {
        return BindingBuilder
                .bind(gameEndedQueue())
                .to(gameExchange())
                .with(RabbitMQConstants.GAME_ENDED);
    }

    @Bean
    Binding achievementAcquiredBinding() {
        return BindingBuilder
                .bind(achievementAcquiredQueue())
                .to(gameExchange())
                .with(RabbitMQConstants.ACHIEVEMENT_ACQUIRED);
    }
}