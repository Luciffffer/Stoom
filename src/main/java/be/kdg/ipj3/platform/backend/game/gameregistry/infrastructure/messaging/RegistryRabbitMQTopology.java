package be.kdg.ipj3.platform.backend.game.gameregistry.infrastructure.messaging;

import org.springframework.amqp.core.*;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import static be.kdg.ipj3.platform.backend.game.gameregistry.infrastructure.messaging.RabbitMQConstants.*;


@Configuration
public class RegistryRabbitMQTopology {

    @Bean
    TopicExchange achievementExchange() {
        return new TopicExchange(ACHIEVEMENT_EVENTS_EXCHANGE_NAME);
    }

    @Bean
    TopicExchange platformEventsExchange() {
        return new TopicExchange(PLATFORM_EVENTS_EXCHANGE_NAME);
    }

    @Bean
    public Queue achievementQueue() {
        return QueueBuilder.durable(ACHIEVEMENTS_QUEUE).build();
    }


    @Bean
    public Binding achievementUnlocked(Queue achievementQueue) {
        return BindingBuilder.bind(achievementQueue)
                .to(achievementExchange())
                .with(ACHIEVEMENT_UNLOCKED);
    }
}
