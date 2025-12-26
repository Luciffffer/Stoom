package be.kdg.ipj3.anticorruptionlayer.infrastructure.messaging;

import org.springframework.amqp.core.*;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;


import static be.kdg.ipj3.anticorruptionlayer.infrastructure.messaging.RabbitMQConstants.*;


@Configuration
public class RegistryRabbitMQTopology {

    @Bean
    TopicExchange gameExchange() {
        return new TopicExchange(GAME_EXCHANGE_NAME);
    }

    @Bean
    public Queue testQueue() {
        return QueueBuilder.durable(TEST_QUEUE).build();
    }


    @Bean
    public Binding gameRegistered(Queue testQueue) {
        return BindingBuilder.bind(testQueue)
                .to(gameExchange())
                .with(GAME_REGISTERED);
    }
}
