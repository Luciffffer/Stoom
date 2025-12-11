package be.kdg.ipj3.chess.backend.infrastructure.config;

import be.kdg.ipj3.chess.backend.infrastructure.websocket.RedisSubscriber;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.redis.connection.RedisConnectionFactory;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.listener.ChannelTopic;
import org.springframework.data.redis.listener.RedisMessageListenerContainer;
import org.springframework.data.redis.listener.adapter.MessageListenerAdapter;
import org.springframework.data.redis.repository.configuration.EnableRedisRepositories;

import static be.kdg.ipj3.chess.backend.infrastructure.config.websocket.WebSocketConstants.WEBSOCKET_CHANNEL;

@Configuration
@EnableRedisRepositories
public class RedisConfig {

    @Bean
    public RedisMessageListenerContainer redisMessageContainer(
            final RedisConnectionFactory connectionFactory,
            final RedisSubscriber redisSubscriber,
            final RedisTemplate<String, Object> redisTemplate
    ) {


        RedisMessageListenerContainer container = new RedisMessageListenerContainer();
        container.setConnectionFactory(connectionFactory);

        // Set redisSubscriber as the message listener
        MessageListenerAdapter listenerAdapter = new MessageListenerAdapter(redisSubscriber);
        listenerAdapter.setSerializer(redisTemplate.getValueSerializer());

        // Add the listener to the specific Pub/Sub channel
        container.addMessageListener(listenerAdapter, new ChannelTopic(WEBSOCKET_CHANNEL));

        return container;
    }

}
