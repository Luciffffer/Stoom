package be.kdg.ipj3.platform.backend.common.infrastructure.config;

import be.kdg.ipj3.platform.backend.common.infrastructure.websockets.RedisSubscriber;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.redis.connection.RedisConnectionFactory;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.listener.ChannelTopic;
import org.springframework.data.redis.listener.RedisMessageListenerContainer;
import org.springframework.data.redis.listener.adapter.MessageListenerAdapter;
import org.springframework.data.redis.repository.configuration.EnableRedisRepositories;
import org.springframework.data.redis.serializer.GenericJackson2JsonRedisSerializer;
import org.springframework.data.redis.serializer.StringRedisSerializer;

import static be.kdg.ipj3.platform.backend.common.infrastructure.config.websockets.WebSocketConstants.WEBSOCKET_CHANNEL;

@Configuration
@EnableRedisRepositories
public class RedisConfig {

    private final ObjectMapper objectMapper;

    public RedisConfig(ObjectMapper objectMapper) {
        this.objectMapper = objectMapper;
    }

    @Bean
    public RedisTemplate<String, Object> redisTemplate(RedisConnectionFactory connectionFactory) {
        var serializer = new GenericJackson2JsonRedisSerializer(objectMapper);

        RedisTemplate<String, Object> template = new RedisTemplate<>();
        template.setConnectionFactory(connectionFactory);
        template.setKeySerializer(new StringRedisSerializer());
        template.setValueSerializer(serializer);
        template.setHashKeySerializer(new StringRedisSerializer());
        template.setHashValueSerializer(serializer);
        return template;
    }

    @Bean
    public RedisTemplate<String, String> redisStringTemplate(RedisConnectionFactory connectionFactory) {
        RedisTemplate<String, String> template = new RedisTemplate<>();
        template.setConnectionFactory(connectionFactory);
        template.setKeySerializer(new StringRedisSerializer());
        template.setValueSerializer(new StringRedisSerializer());
        template.setHashKeySerializer(new StringRedisSerializer());
        template.setHashValueSerializer(new StringRedisSerializer());
        return template;
    }

    /**
     * Configures the Redis message listener container to listen for messages on the WebSocket channel.
     */
    @Bean
    public RedisMessageListenerContainer redisMessageContainer(
            RedisConnectionFactory connectionFactory,
            RedisSubscriber redisSubscriber,
            RedisTemplate<String, Object> redisTemplate) {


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
