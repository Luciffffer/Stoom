package be.kdg.ipj3.platform.backend.user.friend.infrastructure.persistence.friendship.jpa;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface JpaFriendshipRepository extends JpaRepository<JpaFriendshipEntity, UUID> {
    List<JpaFriendshipEntity> findAllByUserAIdOrUserBId(UUID userAId, UUID userBId);
    Optional<JpaFriendshipEntity> findByUserAIdAndUserBId(UUID userAId, UUID userBId);

    @Query("SELECT f FROM JpaFriendshipEntity f WHERE " +
            "(f.userAId = :user1 AND f.userBId = :user2) OR " +
            "(f.userAId = :user2 AND f.userBId = :user1)")
    Optional<JpaFriendshipEntity> findFriendshipBetweenUsers(

            @Param("user1") UUID user1,
            @Param("user2") UUID user2
    );
}
