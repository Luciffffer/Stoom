package be.kdg.ipj3.platform.backend.user.friend.infrastructure.persistence.friendship.jpa;

import be.kdg.ipj3.platform.backend.user.friend.domain.friendship.Friendship;
import be.kdg.ipj3.platform.backend.user.friend.domain.friendship.FriendshipId;
import be.kdg.ipj3.platform.backend.user.profile.domain.user.UserId;
import jakarta.persistence.*;
import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "friendships")
public class JpaFriendshipEntity {

    @Id
    private UUID id;

    @Column(nullable = false)
    private UUID userAId;

    @Column(nullable = false)
    private UUID userBId;

    @Column(nullable = false)
    private LocalDateTime establishedAt;

    protected JpaFriendshipEntity() {} // for JPA


    public JpaFriendshipEntity(UUID id, UUID userAId, UUID userBId, LocalDateTime establishedAt) {
        this.id = id;
        this.userAId = userAId;
        this.userBId = userBId;
        this.establishedAt = establishedAt;
    }

    public static JpaFriendshipEntity fromDomain(Friendship friendship) {
        return new JpaFriendshipEntity(
                friendship.getId().id(),
                friendship.getUserAId().id(),
                friendship.getUserBId().id(),
                friendship.getEstablishedAt()
        );
    }

    public Friendship toDomain() {
        return new Friendship(
                new FriendshipId(id),
                new UserId(userAId),
                new UserId(userBId),
                establishedAt
        );
    }

}
