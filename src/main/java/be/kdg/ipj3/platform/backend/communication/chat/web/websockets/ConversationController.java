package be.kdg.ipj3.platform.backend.communication.chat.web.websockets;

import be.kdg.ipj3.platform.backend.common.api.security.AuthenticatedUserProvider;
import be.kdg.ipj3.platform.backend.common.infrastructure.websockets.RedisWebSocketMessagePublisher;
import be.kdg.ipj3.platform.backend.common.infrastructure.websockets.WebSocketMessagePublisher;
import be.kdg.ipj3.platform.backend.communication.chat.application.MessageService;
import be.kdg.ipj3.platform.backend.communication.chat.domain.conversation.ConversationId;
import be.kdg.ipj3.platform.backend.communication.chat.domain.message.Message;
import be.kdg.ipj3.platform.backend.communication.chat.web.api.dtos.MessageDto;
import be.kdg.ipj3.platform.backend.communication.common.domain.UserId;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.messaging.handler.annotation.DestinationVariable;
import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.messaging.handler.annotation.SendTo;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.stereotype.Controller;

import java.security.Principal;
import java.util.UUID;

@Controller
public class ConversationController {

    private static final Logger log = LogManager.getLogger(ConversationController.class);
    private final MessageService messageService;

    private final WebSocketMessagePublisher messagePublisher;


    public ConversationController(AuthenticatedUserProvider authenticatedUserProvider, MessageService messageService, RedisWebSocketMessagePublisher messagePublisher) {
        this.messageService = messageService;
        this.messagePublisher = messagePublisher;
    }

    // /app/conversation.{conversationId}.send
    @MessageMapping("/conversation.{conversationId}.send")
    public void sendMessage(
            Principal principal,
            @DestinationVariable UUID conversationId,
            @Payload NewMessageDto newMessage
    ) {
        Jwt jwt = (Jwt) ((UsernamePasswordAuthenticationToken) principal).getPrincipal();
        UUID userId = UUID.fromString(jwt.getClaimAsString("sub"));

        log.info("User {} sent message {} in conversation {}", userId, newMessage.content(), conversationId);

        Message message = messageService.addMessageToConversation(newMessage.content(), new UserId(userId), new ConversationId(conversationId));
        MessageDto messageDto = MessageDto.from(message);

        String topic = "/topic/conversation." + conversationId;
        messagePublisher.publish(topic, messageDto);

    }
}
