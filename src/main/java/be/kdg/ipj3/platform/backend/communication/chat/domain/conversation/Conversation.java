package be.kdg.ipj3.platform.backend.communication.chat.domain.conversation;

import be.kdg.ipj3.platform.backend.common.domain.AggregateRoot;
import be.kdg.ipj3.platform.backend.communication.internalapi.ConversationId;
import be.kdg.ipj3.platform.backend.game.internalapi.GameId;
import be.kdg.ipj3.platform.backend.user.internalapi.UserId;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Represents a conversation between users. A conversation can be a direct message
 * between two users or a group chat with three or more users.
 */
@org.jmolecules.ddd.annotation.AggregateRoot
public class Conversation extends AggregateRoot {

    private final ConversationId id;
    private final List<UserId> participants;
    private final ConversationType type;
    private final LocalDateTime created;
    private final GameId gameId;




    /**
     * Do not use this constructor directly in domain logic. Instead, use
     * {@link #createDirectMessage(UserId, UserId)} or {@link #createGroupChat(List, GameId)}.
     * Creates a new Conversation. This constructor checks that the list of participants
     * matches the rules for the given chat type.
     */
    public Conversation(ConversationId id, List<UserId> participants, ConversationType type, LocalDateTime created, GameId gameId) {
        if (participants == null || participants.isEmpty()) {
            throw new IllegalArgumentException("Participants list cannot be empty.");
        }

        long distinct = participants.stream().distinct().count();
        if (distinct != participants.size()) {
            throw new IllegalArgumentException("Participants list contains duplicate users.");
        }

        if (type == ConversationType.DIRECT && participants.size() != 2) {
        throw new IllegalArgumentException("A direct conversation must have exactly 2 participants.");
        }
        if (type == ConversationType.GROUP && participants.size() < 2) {
            throw new IllegalArgumentException("A group chat must have at least 2 participants.");
        }
        if(type == ConversationType.AIBOT && participants.size() != 1) {
            throw new IllegalArgumentException("An AI bot conversation must have exactly 1 participant.");
        }

        // We dont enforce any rules for gameId here, it can be null if in futute we support non-game related group conversations.

        this.id = id;
        this.participants = List.copyOf(participants);
        this.type = type;
        this.created = created;
        this.gameId = gameId;
    }

    public Conversation(ConversationId id, List<UserId> participants, ConversationType type, LocalDateTime created) {
        this(id, participants, type, created, null);
    }

    /**
     * Creates a new direct message conversation between two users.
     */
    public static Conversation createDirectMessage(UserId userA, UserId userB) {

        if (userA == null || userB == null) {
            throw new IllegalArgumentException("UserIds must not be null.");
        }
        return new Conversation(
                ConversationId.create(),
                List.of(userA, userB),
                ConversationType.DIRECT,
                LocalDateTime.now()
        );
    }

    /**
     * Creates a new group chat with three or more users.
     */
    public static Conversation createGroupChat(List<UserId> participants, GameId gameId) {
        return new Conversation(
                ConversationId.create(),
                participants,
                ConversationType.GROUP,
                LocalDateTime.now(),
                gameId
        );
    }

    /**
     * Creates a new AI bot conversation with one user.
     */
    public static Conversation createAIBotConversation(UserId user) {
        return new Conversation(
                ConversationId.create(),
                List.of(user),
                ConversationType.AIBOT,
                LocalDateTime.now()
        );
    }

    /**
     * Removes a participant from a GROUP conversation.
     */
    public Conversation removeParticipant(UserId userId) {
        if (type != ConversationType.GROUP) {
            throw new UnsupportedOperationException("Can only remove participants from GROUP conversations.");
        }

        if(!participants.contains(userId)) {
            throw new IllegalArgumentException("User is not a participant in this conversation.");
        }

        // Delete the participant
        List<UserId> updatedParticipants = participants.stream()
                .filter(participant -> !participant.equals(userId))
                .toList();

        // Publish domain event if last participant left, for deletion of conversation
        if(participants.size() == 0){
            addDomainEvent(new ConversationLastParticipantLeftEvent(
                    this.id
            ));
        }

        return new Conversation(
                this.id,
                updatedParticipants,
                this.type,
                this.created,
                this.gameId
        );
    }

    public boolean isParticipant(UserId userId) {
        return participants.contains(userId);
    }

    public LocalDateTime getCreated() {
        return created;
    }

    public ConversationId getId() {
        return id;
    }

    public List<UserId> getParticipants() {
        return participants;
    }

    public ConversationType getType() {
        return type;
    }

    public GameId getGameId() {
        return gameId;
    }
}
