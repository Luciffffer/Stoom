package be.kdg.ipj3.platform.backend.communication.chat.infrastructure.persistence.conversation.jpa;

import be.kdg.ipj3.platform.backend.communication.chat.domain.conversation.Conversation;
import be.kdg.ipj3.platform.backend.communication.chat.domain.conversation.ConversationType;
import be.kdg.ipj3.platform.backend.communication.internalapi.ConversationId;
import be.kdg.ipj3.platform.backend.game.internalapi.GameId;
import be.kdg.ipj3.platform.backend.user.internalapi.UserId;
import jakarta.persistence.*;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Entity
@Table(name = "conversations")
public class JpaConversationEntity {

    @Id
    private UUID id;

    @ElementCollection
    @CollectionTable(
            name = "conversation_participants",
            joinColumns = @JoinColumn(name = "conversation_id")
    )
    @Column(name = "user_id", nullable = false)
    private List<UUID> participantUserIds;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private ConversationType type;

    @Column(nullable = false)
    private LocalDateTime created;

    private String gameId;

    protected JpaConversationEntity() {} // Required by JPA

    public JpaConversationEntity(UUID id, List<UUID> participantUserIds, ConversationType type, LocalDateTime created, String gameId) {

        this.created = created;
        this.id = id;
        this.participantUserIds = participantUserIds;
        this.type = type;
        this.gameId = gameId;
    }



    public static JpaConversationEntity fromDomain(Conversation conversation) {
        return new JpaConversationEntity(
                conversation.getId().id(),
                conversation.getParticipants()
                        .stream()
                        .map(UserId::id)
                        .toList(),
                conversation.getType(),
                conversation.getCreated(),
                conversation.getGameId() != null ? conversation.getGameId().value() : null
        );
    }

    public Conversation toDomain() {
        List<UserId> participants =
                participantUserIds.stream()
                        .map(UserId::new)
                        .toList();

        return new Conversation( new ConversationId(id),  participants, type, created, new GameId(gameId));
    }
}