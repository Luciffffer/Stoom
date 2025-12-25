package be.kdg.ipj3.platform.backend.communication.chat.web.api;

import be.kdg.ipj3.platform.backend.communication.chat.application.ConversationService;
import be.kdg.ipj3.platform.backend.communication.chat.domain.conversation.Conversation;
import be.kdg.ipj3.platform.backend.communication.chat.domain.conversation.ConversationType;
import be.kdg.ipj3.platform.backend.communication.internalapi.ConversationApi;
import be.kdg.ipj3.platform.backend.communication.internalapi.ConversationTypeView;
import be.kdg.ipj3.platform.backend.communication.internalapi.ConversationView;
import be.kdg.ipj3.platform.backend.game.internalapi.GameId;
import be.kdg.ipj3.platform.backend.user.internalapi.UserApi;
import be.kdg.ipj3.platform.backend.user.internalapi.UserId;
import be.kdg.ipj3.platform.backend.user.internalapi.UserView;
import be.kdg.ipj3.platform.backend.user.profile.application.UserService;
import be.kdg.ipj3.platform.backend.user.profile.domain.User;
import org.springframework.stereotype.Component;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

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
    public ConversationView createGroupConversation(List<UUID> participantIds, GameId gameId) {
        // Convert UUIDs to UserId
        List<UserId> userIds = participantIds.stream()
                .map(UserId::new)
                .collect(Collectors.toList());

        Conversation conversation = conversationService.create(ConversationType.GROUP, userIds, gameId);
        return mapToView(conversation);
    }

    private ConversationView mapToView(Conversation conversation) {
        List<UUID> participantUUIDs = conversation.getParticipants().stream()
                .map(UserId::id)
                .collect(Collectors.toList());

        ConversationTypeView typeView = ConversationTypeView.valueOf(conversation.getType().name());

        return new ConversationView(
                conversation.getId(),
                participantUUIDs,
                typeView,
                conversation.getCreated()
        );
    }
}