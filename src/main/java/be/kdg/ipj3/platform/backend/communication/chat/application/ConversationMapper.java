package be.kdg.ipj3.platform.backend.communication.chat.application;

import be.kdg.ipj3.platform.backend.common.infrastructure.files.PublicFileManager;
import be.kdg.ipj3.platform.backend.communication.chat.domain.conversation.Conversation;
import be.kdg.ipj3.platform.backend.communication.chat.web.api.dtos.ChatUserDto;
import be.kdg.ipj3.platform.backend.communication.chat.web.api.dtos.ConversationDto;
import be.kdg.ipj3.platform.backend.user.internalapi.UserApi;
import be.kdg.ipj3.platform.backend.user.internalapi.UserView;
import org.springframework.stereotype.Service;

import java.util.List;

import static java.util.Arrays.stream;

@Service
public class ConversationMapper {
    private final UserApi userApi;
    private final PublicFileManager publicFileManager;

    public ConversationMapper(UserApi userApi, PublicFileManager publicFileManager) {
        this.userApi = userApi;
        this.publicFileManager = publicFileManager;
    }


    public ConversationDto toDto(Conversation conversation) {

        List<ChatUserDto> participants = conversation.getParticipants()
                .stream()
                .map(userId -> {
                    UserView user = userApi.getUserById(userId.id());
                    return new ChatUserDto(
                            user.id(),
                            user.username(),
                            user.avatarUrl() != null ?   publicFileManager.getPublicUrl(user.avatarUrl()) : null
                    );
                })
                .toList();

        return new ConversationDto(
                conversation.getId().id(),
                participants,
                conversation.getType(),
                conversation.getCreated()
        );
    }

    public List<ConversationDto> toDto(List<Conversation> conversations) {
        return conversations.stream()
                .map(this::toDto)
                .toList();
    }
}
