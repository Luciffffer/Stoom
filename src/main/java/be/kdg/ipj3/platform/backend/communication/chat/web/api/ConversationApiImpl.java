package be.kdg.ipj3.platform.backend.communication.chat.web.api;

import be.kdg.ipj3.platform.backend.communication.chat.application.ConversationService;
import be.kdg.ipj3.platform.backend.communication.chat.application.dtos.ChatUserDto;
import be.kdg.ipj3.platform.backend.communication.chat.application.dtos.ConversationDto;
import be.kdg.ipj3.platform.backend.communication.chat.domain.conversation.Conversation;
import be.kdg.ipj3.platform.backend.communication.chat.domain.conversation.ConversationType;
import be.kdg.ipj3.platform.backend.communication.internalapi.ConversationApi;
import be.kdg.ipj3.platform.backend.communication.internalapi.ConversationId;
import be.kdg.ipj3.platform.backend.game.internalapi.GameId;
import be.kdg.ipj3.platform.backend.user.internalapi.UserId;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Transactional
@Component
public class ConversationApiImpl implements ConversationApi {

    private final ConversationService conversationService;

    public ConversationApiImpl(ConversationService conversationService) {
        this.conversationService = conversationService;
    }

    @Override
    public ConversationId createGroupConversation(List<UUID> participantIds, GameId gameId) {
        // Convert UUIDs to UserId
        List<UserId> userIds = participantIds.stream()
                .map(UserId::new)
                .collect(Collectors.toList());

        ConversationDto conversation = conversationService.create(ConversationType.GROUP, userIds, gameId);
        return new ConversationId(conversation.id());
    }


}