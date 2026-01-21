package be.kdg.ipj3.platform.backend.common.infrastructure.config;

import org.springframework.amqp.support.converter.DefaultClassMapper;
import org.springframework.amqp.support.converter.Jackson2JsonMessageConverter;
import org.springframework.amqp.support.converter.MessageConverter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class RabbitMQConfig {
    @Bean
    MessageConverter jackson2JsonMessageConverter() {
        var converter = new Jackson2JsonMessageConverter();

        var classMapper = new DefaultClassMapper();
        classMapper.setTrustedPackages("be.kdg.ipj3.messages");

        converter.setClassMapper(classMapper);
        return converter;
    }
}
