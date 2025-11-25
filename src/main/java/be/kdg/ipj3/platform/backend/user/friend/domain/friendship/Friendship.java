package be.kdg.ipj3.platform.backend.user.friend.domain.friendship;

import be.kdg.ipj3.platform.backend.user.profile.domain.UserId;
import org.jmolecules.ddd.annotation.AggregateRoot;

import java.time.LocalDateTime;

@AggregateRoot
public class Friendship {

    private final FriendshipId id;
    private final UserId userAId;
    private final UserId userBId;
    private final LocalDateTime establishedAt;


    public Friendship(FriendshipId id, UserId userAId, UserId userBId, LocalDateTime establishedAt ) {
        this.id = id;
        this.userAId = userAId;
        this.userBId = userBId;
        this.establishedAt = establishedAt;
    }

    /**
     * Establishes a new friendship between two users.
     * @param userAId the ID of the first user
     * @param userBId the ID of the second user
     * @return a new Friendship instance
     * @throws IllegalArgumentException if both user IDs are the same
     */
    public static Friendship establish(UserId userAId, UserId userBId) {
        if (userAId.equals(userBId)) {
            throw new IllegalArgumentException("A user cannot befriend themselves.");
        }
        return new Friendship(FriendshipId.create(), userAId, userBId, LocalDateTime.now());
    }

    /**
     * Checks if the friendship involves the given user.
     * @param userId the user ID to check
     * @return true if the friendship involves the user, false otherwise
     */
    public boolean involves(UserId userId) {
        return userAId.equals(userId) || userBId.equals(userId);
    }


    public LocalDateTime getEstablishedAt() { return establishedAt; }

    public FriendshipId getId() { return id; }

    public UserId getUserAId() { return userAId; }

    public UserId getUserBId() { return userBId; }
}
