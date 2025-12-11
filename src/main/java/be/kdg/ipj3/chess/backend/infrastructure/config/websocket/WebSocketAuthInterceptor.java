package be.kdg.ipj3.chess.backend.infrastructure.config.websocket;

import be.kdg.ipj3.chess.backend.application.auth.GameTicketService;
import org.springframework.messaging.Message;
import org.springframework.messaging.MessageChannel;
import org.springframework.messaging.simp.stomp.StompCommand;
import org.springframework.messaging.simp.stomp.StompHeaderAccessor;
import org.springframework.messaging.support.ChannelInterceptor;
import org.springframework.messaging.support.MessageHeaderAccessor;
import org.springframework.stereotype.Component;

@Component
public class WebSocketAuthInterceptor implements ChannelInterceptor {

    private final GameTicketService gameTicketService;

    public WebSocketAuthInterceptor(GameTicketService gameTicketService) {
        this.gameTicketService = gameTicketService;
    }

    @Override
    public Message<?> preSend(Message<?> message, MessageChannel channel) {
        StompHeaderAccessor accessor = MessageHeaderAccessor.getAccessor(message, StompHeaderAccessor.class);

        // Only intercept CONNECT messages
        assert accessor != null;
        if (StompCommand.CONNECT.equals(accessor.getCommand())) {
            String ticket = accessor.getFirstNativeHeader("ticket");

            if (ticket == null) {
                throw new IllegalArgumentException("Missing ticket header");
            }

            // Validate the ticket
            GameTicketService.TokenClaims claims = gameTicketService.validate(ticket);

            accessor.setUser(new MatchPrincipal(claims.userId(), claims.matchId()));
        }
        return message;
    }

}
