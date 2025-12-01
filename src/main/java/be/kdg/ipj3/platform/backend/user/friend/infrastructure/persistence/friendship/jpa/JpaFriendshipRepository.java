package be.kdg.ipj3.platform.backend.user.friend.infrastructure.persistence.friendship.jpa;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface JpaFriendshipRepository extends JpaRepository<JpaFriendshipEntity, UUID> {
    List<JpaFriendshipEntity> findAllByUserAIdOrUserBId(UUID userAId, UUID userBId);
    Optional<JpaFriendshipEntity> findByUserAIdAndUserBId(UUID userAId, UUID userBId);
}
