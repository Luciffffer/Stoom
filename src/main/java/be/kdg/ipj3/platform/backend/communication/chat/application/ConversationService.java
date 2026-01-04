package be.kdg.ipj3.platform.backend.communication.chat.application;

import be.kdg.ipj3.platform.backend.common.domain.DomainEventPublisher;
import be.kdg.ipj3.platform.backend.common.domain.exception.ForbiddenException;
import be.kdg.ipj3.platform.backend.common.infrastructure.files.PublicFileManager;
import be.kdg.ipj3.platform.backend.communication.chat.application.dtos.ChatUserDto;
import be.kdg.ipj3.platform.backend.communication.chat.application.dtos.ConversationDto;
import be.kdg.ipj3.platform.backend.communication.chat.domain.conversation.ConversationType;
import be.kdg.ipj3.platform.backend.communication.chat.domain.conversation.Conversation;
import be.kdg.ipj3.platform.backend.communication.api.ConversationId;
import be.kdg.ipj3.platform.backend.communication.chat.domain.conversation.ConversationRepository;
import be.kdg.ipj3.platform.backend.game.api.GameApi;
import be.kdg.ipj3.platform.backend.game.api.GameId;
import be.kdg.ipj3.platform.backend.user.api.*;
import be.kdg.ipj3.platform.backend.user.api.dtos.CosmeticTypeDto;
import jakarta.transaction.Transactional;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Transactional
@Service
public class ConversationService {

    private static final Logger log = LogManager.getLogger(ConversationService.class);
    private final ConversationRepository conversationRepository;
    private final UserApi userApi;
    private final PublicFileManager publicFileManager;
    private final GameApi gameApi;
    private final DomainEventPublisher domainEventPublisher;
    private final UserCosmeticApi userCosmeticApi;



    public ConversationService(ConversationRepository conversationRepository, UserApi userApi, PublicFileManager publicFileManager, GameApi gameApi, ApplicationEventPublisher eventPublisher, DomainEventPublisher domainEventPublisher, UserCosmeticApi userCosmeticApi) {
        this.conversationRepository = conversationRepository;
        this.userApi = userApi;
        this.publicFileManager = publicFileManager;
        this.gameApi = gameApi;
        this.domainEventPublisher = domainEventPublisher;
        this.userCosmeticApi = userCosmeticApi;
    }

    public ConversationDto getConversationById(UserId requesterId, ConversationId conversationId) {
        Conversation conversation = conversationRepository.findById(conversationId)
                .orElseThrow(conversationId::notFound);

        if(!conversation.isParticipant(requesterId)) {
            throw new ForbiddenException("User is not allowed to access this conversation.");
        }

        // map to dto

        return mapToDto(conversation);
    }

    public List<ConversationDto> getConversationsOfUser(UserId userId) {
        List<Conversation> conversations =  conversationRepository.findAllOfUser(userId);
        return mapToDto(conversations);
    }

    public void removeParticipant(ConversationId conversationId, UserId userId) {
        Conversation conversation = conversationRepository.findById(conversationId)
                .orElseThrow(conversationId::notFound);

        conversation.removeParticipant(userId);

        // publish domain events
        domainEventPublisher.publishEvents(conversation);

        conversationRepository.save(conversation);
    }


    /*
     * For DIRECT conversations, exactly 2 participants are required.
     * For GROUP conversations, at least 2 participants are required. OPTIONAL gameId can be provided.
     * For AIBOT conversations, exactly 1 participant is required.
     */
    public ConversationDto create(ConversationType type, List<UserId> participantIds, GameId gameId) {
        if (type == ConversationType.DIRECT) {
            if (participantIds.size() != 2) {
                throw new IllegalArgumentException("Direct message conversations must have exactly 2 participants.");
            }
            UserId userA = participantIds.get(0);
            UserId userB = participantIds.get(1);
            return createDirectConversation(userA, userB);
        }
        if(type == ConversationType.GROUP) {
            if( participantIds.isEmpty()) {
                throw new IllegalArgumentException("Group chat conversations must have at least 1 participants.");
            }
            return createGroupConversation(participantIds, gameId);
        }
        if(type == ConversationType.AIBOT){
            if(participantIds.size() != 1) {
                throw new IllegalArgumentException("AI bot conversations must have exactly 1 participant.");
            }
            return createAIBotConversation(participantIds.getFirst());

        }
        throw new UnsupportedOperationException("Conversation type not supported: " + type);
    }

    private ConversationDto createDirectConversation(UserId userA, UserId userB) {
        // Check if conversation already exists
        Optional<Conversation> existing = conversationRepository.findDirectBetween(userA, userB);

        if (existing.isPresent()) {
            return mapToDto(existing.get()); // Return existing instead of creating a duplicate
        }

        Conversation conversation = Conversation.createDirectMessage(userA, userB);
        conversationRepository.save(conversation);
        return mapToDto(conversation);
    }

    private ConversationDto createGroupConversation(List<UserId> participantIds, GameId gameId) {
        Conversation conversation = Conversation.createGroupChat(participantIds, gameId);
        conversationRepository.save(conversation);
        return mapToDto(conversation);
    }

    private ConversationDto createAIBotConversation(UserId userId) {
        // Check if AI bot conversation already exists
        Optional<Conversation> existing = conversationRepository.findAiBotFor(userId);

        if (existing.isPresent()) {
            return mapToDto(existing.get()); // Return existing instead of creating a duplicate
        }

        Conversation conversation = Conversation.createAIBotConversation(userId);
        conversationRepository.save(conversation);
        return mapToDto(conversation);
    }



    private List<ConversationDto> mapToDto(List<Conversation> conversations) {
        return conversations.stream()
                .map(this::mapToDto)
                .toList();
    }


    private ConversationDto mapToDto(Conversation conversation) {
        List<ChatUserDto> participants = conversation.getParticipants()
                .stream()
                .map(userId -> {
                    UserView user = userApi.getUserById(userId.id());

                    // Get active avatar frame cosmetic
                    String avatarFrameUrl = userCosmeticApi.getActiveUserCosmeticOfType(
                                    new UserId(user.id()),
                                    CosmeticTypeDto.AVATAR_FRAME
                            )
                            .map(cosmetic -> cosmetic.imageUrl())
                            .orElse(null);

                    return new ChatUserDto(
                            user.id(),
                            user.username(),
                            publicFileManager.getPublicUrl(user.avatarUrl()),
                            avatarFrameUrl
                    );
                })
                .toList();

        String gameIdValue = null;
        String gameTitle = null;
        String gameCoverUrl = null;
        if (conversation.getGameId() != null && conversation.getGameId().value() != null) {
            gameIdValue = conversation.getGameId().value();

            try{
                var game = gameApi.getGameById(conversation.getGameId());
                gameTitle = game.gameSpecs().title();
                gameCoverUrl = game.gameSpecs().coverImageUrl();
            }
            catch(Exception e){
                log.info("Could not fetch game info for gameId: {}", conversation.getGameId().value());
                gameTitle = null;
                gameCoverUrl = null;
            }

        }

        return new ConversationDto(
                conversation.getId().id(),
                participants,
                conversation.getType(),
                conversation.getCreated(),
                gameIdValue,
                gameTitle,
                gameCoverUrl
        );
    }

}
