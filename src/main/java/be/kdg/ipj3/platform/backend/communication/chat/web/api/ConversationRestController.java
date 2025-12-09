package be.kdg.ipj3.platform.backend.communication.chat.web.api;

import be.kdg.ipj3.platform.backend.common.api.security.AuthenticatedUserProvider;
import be.kdg.ipj3.platform.backend.common.domain.exception.ForbiddenException;
import be.kdg.ipj3.platform.backend.communication.chat.application.ConversationMapper;
import be.kdg.ipj3.platform.backend.communication.chat.application.ConversationService;
import be.kdg.ipj3.platform.backend.communication.chat.application.MessageService;
import be.kdg.ipj3.platform.backend.communication.chat.domain.conversation.Conversation;
import be.kdg.ipj3.platform.backend.communication.chat.domain.conversation.ConversationId;
import be.kdg.ipj3.platform.backend.communication.chat.domain.message.Message;
import be.kdg.ipj3.platform.backend.communication.chat.domain.message.MessageId;
import be.kdg.ipj3.platform.backend.communication.chat.web.api.dtos.ConversationDto;
import be.kdg.ipj3.platform.backend.communication.chat.web.api.dtos.MessageDto;
import be.kdg.ipj3.platform.backend.communication.chat.web.api.dtos.NewConversationDto;
import be.kdg.ipj3.platform.backend.communication.common.domain.UserId;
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
    private final ConversationMapper conversationMapper;
    private final AuthenticatedUserProvider authenticatedUserProvider;
    private final MessageService messageService;


    public ConversationRestController(AuthenticatedUserProvider authenticatedUserProvider, ConversationService conversationService, ConversationMapper conversationMapper, MessageService messageService) {
        this.authenticatedUserProvider = authenticatedUserProvider;
        this.conversationService = conversationService;
        this.conversationMapper = conversationMapper;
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

        Conversation conversation = conversationService.create(dto.type(), participantIds);
        return conversationMapper.toDto(conversation);
    }


    @GetMapping("/{conversationId}")
    public ConversationDto getConversation(@PathVariable UUID conversationId) {
        final UserId requesterId = new UserId(authenticatedUserProvider.getUserId());
        Conversation conversation = conversationService.getConversationById(requesterId, new ConversationId(conversationId));
        return conversationMapper.toDto(conversation);
    }

    @GetMapping("/{conversationId}/messages")
    public List<MessageDto> getMessages(
            @PathVariable UUID conversationId,
            @RequestParam(required = false) Optional<UUID> beforeMessageId,
            @RequestParam(required = false, defaultValue = "20") @Min(1) @Max(100) Integer limit
    ) {
        final UserId requesterId = new UserId(authenticatedUserProvider.getUserId());
        List<Message> messages = messageService.getMessagesAsc(
                requesterId,
                new ConversationId(conversationId),
                limit,
                beforeMessageId.map(MessageId::new)
        );

        return messages.stream().map(MessageDto::from).toList();

    }

    @GetMapping()
    public List<ConversationDto> getConversationsOfUser() {
        log.info("Getting conversations");
        log.info("Getting conversations of user {}", authenticatedUserProvider.getUserId());
        UserId authenticatedUserId = new UserId(authenticatedUserProvider.getUserId());
        List<Conversation> conversations = conversationService.getConversationsOfUser(authenticatedUserId);
        return conversationMapper.toDto(conversations);
    }
}