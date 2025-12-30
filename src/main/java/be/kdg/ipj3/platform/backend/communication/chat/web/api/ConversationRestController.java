package be.kdg.ipj3.platform.backend.communication.chat.web.api;

import be.kdg.ipj3.platform.backend.common.api.security.AuthenticatedUserProvider;
import be.kdg.ipj3.platform.backend.common.domain.exception.ForbiddenException;
import be.kdg.ipj3.platform.backend.communication.chat.application.ConversationService;
import be.kdg.ipj3.platform.backend.communication.chat.application.MessageService;
import be.kdg.ipj3.platform.backend.communication.chat.domain.conversation.Conversation;
import be.kdg.ipj3.platform.backend.communication.internalapi.ConversationId;
import be.kdg.ipj3.platform.backend.communication.chat.domain.message.Message;
import be.kdg.ipj3.platform.backend.communication.chat.domain.message.MessageId;
import be.kdg.ipj3.platform.backend.communication.chat.application.dtos.ConversationDto;
import be.kdg.ipj3.platform.backend.communication.chat.web.api.dtos.MessageDto;
import be.kdg.ipj3.platform.backend.communication.chat.web.api.dtos.MessagesResponseDto;
import be.kdg.ipj3.platform.backend.communication.chat.web.api.dtos.NewConversationDto;
import be.kdg.ipj3.platform.backend.user.internalapi.UserId;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@RestController
@RequestMapping("/api/conversations")
public class ConversationRestController {

    private static final Logger log = LogManager.getLogger(ConversationRestController.class);
    private final ConversationService conversationService;
    private final AuthenticatedUserProvider authenticatedUserProvider;
    private final MessageService messageService;

    public ConversationRestController(AuthenticatedUserProvider authenticatedUserProvider, ConversationService conversationService , MessageService messageService) {
        this.authenticatedUserProvider = authenticatedUserProvider;
        this.conversationService = conversationService;
        this.messageService = messageService;
    }

    @PostMapping("")
    public ConversationDto createConversation(@RequestBody NewConversationDto dto) {
        final UserId authenticatedUserId = new UserId(authenticatedUserProvider.getUserId());
        // check if user is one of the participants
        if (!dto.participantIds().contains(authenticatedUserId.id())) {
            throw new ForbiddenException("User is not allowed to create conversation.");
        }
        // create
        List<UserId> participantIds = dto.participantIds()
                .stream()
                .map(UserId::new)
                .toList();

        return conversationService.create(dto.type(), participantIds, null);
    }



    @DeleteMapping("/{conversationId}/participants/{userId}")
    public void leaveConversation(
            @PathVariable UUID conversationId,
            @PathVariable UUID userId
    ) {
        final UserId requesterId = new UserId(authenticatedUserProvider.getUserId());

        if (!requesterId.equals(new UserId(userId))) {
            throw new ForbiddenException(
                    String.format("You can only remove yourself from a conversation. %s tried to remove %s",
                            requesterId.id(), userId)
            );
        }
        conversationService.removeParticipant(
                new ConversationId(conversationId),
                requesterId
        );
    }

    @GetMapping("/{conversationId}")
    public ConversationDto getConversation(@PathVariable UUID conversationId) {
        final UserId requesterId = new UserId(authenticatedUserProvider.getUserId());
        return conversationService.getConversationById(requesterId, new ConversationId(conversationId));
    }

    @GetMapping("/{conversationId}/messages")
    public MessagesResponseDto getMessages(
            @PathVariable UUID conversationId,
            @RequestParam(required = false) Optional<UUID> beforeMessageId,
            @RequestParam(required = false, defaultValue = "20") @Min(1) @Max(100) Integer limit
    ) {
        UserId requesterId = new UserId(authenticatedUserProvider.getUserId());
        List<Message> messages = messageService.getMessagesAsc(
                requesterId,
                new ConversationId(conversationId),
                limit,
                beforeMessageId.map(MessageId::new)
        );

        boolean hasMore = !messages.isEmpty() &&
                messageService.existsOlderMessage(
                        new ConversationId(conversationId),
                        messages.get(0).getId()
                );

        UUID nextCursor = messages.isEmpty() ? null : messages.get(0).getId().id();

        return new MessagesResponseDto(messages.stream().map(MessageDto::from).toList(), hasMore, nextCursor);
    }


    @GetMapping()
    public List<ConversationDto> getConversationsOfUser() {
        log.info("Getting conversations");
        log.info("Getting conversations of user {}", authenticatedUserProvider.getUserId());
        UserId authenticatedUserId = new UserId(authenticatedUserProvider.getUserId());
        return conversationService.getConversationsOfUser(authenticatedUserId);
    }
}