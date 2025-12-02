package be.kdg.ipj3.tictactoe.backend.infrastructure.messaging.config;

import org.springframework.amqp.core.*;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import static be.kdg.ipj3.tictactoe.backend.infrastructure.messaging.RabbitMQConstants.GAME_EVENTS_EXCHANGE_NAME;


@Configuration
public class RabbitMQTopology {

    @Bean
    TopicExchange achievementExchange() {
        return new TopicExchange(GAME_EVENTS_EXCHANGE_NAME);
    }
}
