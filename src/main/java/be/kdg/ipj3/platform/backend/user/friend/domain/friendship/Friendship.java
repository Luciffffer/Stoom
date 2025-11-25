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
     * Guaranteed ordering: smaller UUID -> userA, larger UUID -> userB.
     * @throws IllegalArgumentException if both user IDs are the same
     */
    public static Friendship establish(UserId a, UserId b) {
        if (a.equals(b)) {
            throw new IllegalArgumentException("A user cannot befriend themselves.");
        }

        // always store smallest UUID first
        UserId first = a.id().compareTo(b.id()) < 0 ? a : b;
        UserId second = a.id().compareTo(b.id()) < 0 ? b : a;

        return new Friendship(FriendshipId.create(), first, second, LocalDateTime.now());
    }

    /**
     * Given one user ID, returns the ID of the other user in the friendship.
     * @param requester the user ID of the requester
     * @return the user ID of the other user in the friendship
     * @throws IllegalArgumentException if the requester is not part of this friendship
     */
    public UserId getOtherUser(UserId requester) {
        if (userAId.equals(requester)) return userBId;
        if (userBId.equals(requester)) return userAId;
        throw new IllegalArgumentException("Requester is not part of this friendship");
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
