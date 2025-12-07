package be.kdg.ipj3.platform.backend.communication.chat.web.websockets;

import be.kdg.ipj3.platform.backend.common.api.security.AuthenticatedUserProvider;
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
    private final AuthenticatedUserProvider authenticatedUserProvider;
    private final MessageService messageService;


    public ConversationController(AuthenticatedUserProvider authenticatedUserProvider, MessageService messageService) {
        this.authenticatedUserProvider = authenticatedUserProvider;
        this.messageService = messageService;
    }

    @MessageMapping("/conversation.{conversationId}.send")
    @SendTo("/topic/conversation.{conversationId}")
    public MessageDto sendMessage(
            Principal principal,
            @DestinationVariable UUID conversationId,
            @Payload NewMessageDto newMessage
    ) {
        Jwt jwt = (Jwt) ((UsernamePasswordAuthenticationToken) principal).getPrincipal();
        UUID userId = UUID.fromString(jwt.getClaimAsString("sub"));

        log.info("User {} sent message {} in conversation {}", userId, newMessage.content(), conversationId);

//        UUID userId = authenticatedUserProvider.getUserId();
//        log.info("Received websocket message for conversation {}: {} from user: {} ", conversationId, message, userId);

        Message message = messageService.addMessageToConversation(newMessage.content(), new UserId(userId), new ConversationId(conversationId));

        // send to subscribers
        return MessageDto.from(message);
    }
}
