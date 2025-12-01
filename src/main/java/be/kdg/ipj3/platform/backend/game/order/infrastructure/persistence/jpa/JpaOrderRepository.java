package be.kdg.ipj3.platform.backend.game.order.infrastructure.persistence.jpa;

import be.kdg.ipj3.platform.backend.game.order.domain.OrderStatus;
import be.kdg.ipj3.platform.backend.user.friend.domain.friendrequest.FriendRequestStatus;
import be.kdg.ipj3.platform.backend.user.friend.infrastructure.persistence.friendrequest.jpa.JpaFriendRequestEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface JpaOrderRepository extends JpaRepository<JpaOrderEntity, UUID> {
    List<JpaOrderEntity> findByUserId(UUID userId);
    List<JpaOrderEntity> findByUserIdAndGameId(UUID userId, String gameId);
    List<JpaOrderEntity> findByUserIdAndGameIdAndStatus(UUID userId, String gameId, OrderStatus orderStatus);
}

