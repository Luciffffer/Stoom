package be.kdg.ipj3.platform.backend.common.infrastructure.config.websockets;

import org.springframework.context.annotation.Configuration;
import org.springframework.messaging.simp.config.ChannelRegistration;
import org.springframework.messaging.simp.config.MessageBrokerRegistry;
import org.springframework.web.socket.config.annotation.EnableWebSocketMessageBroker;
import org.springframework.web.socket.config.annotation.StompEndpointRegistry;
import org.springframework.web.socket.config.annotation.WebSocketMessageBrokerConfigurer;

@Configuration
@EnableWebSocketMessageBroker
public class WebSocketConfig implements WebSocketMessageBrokerConfigurer {

    private final JwtChannelInterceptor jwtChannelInterceptor;

    public WebSocketConfig(JwtChannelInterceptor jwtChannelInterceptor) {
        this.jwtChannelInterceptor = jwtChannelInterceptor;
    }

    @Override
    public void configureMessageBroker(MessageBrokerRegistry config) {
        // Defines where messages for the client (frontend) are routed.
        // config.enableSimpleBroker("/topic"); not scalable (in-memory broker)
        // Redis now handles the message brokering

        // The prefix for "application destinations" remains the same
        config.setApplicationDestinationPrefixes("/app");
    }

    @Override
    public void registerStompEndpoints(StompEndpointRegistry registry) {
        // Registers the STOMP endpoint the clients will use to connect.
        // The WebSocket handshake will be initiated here.
        registry.addEndpoint("api/ws") // The URL path to connect to
                .setAllowedOrigins("http://localhost:5173")
                .withSockJS();

    }

    /**
     * Intercepts inbound messages to handle JWT authentication.
     */
    @Override
    public void configureClientInboundChannel(ChannelRegistration registration) {
        registration.interceptors(jwtChannelInterceptor);
    }
}