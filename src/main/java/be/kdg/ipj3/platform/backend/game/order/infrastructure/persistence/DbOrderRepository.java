package be.kdg.ipj3.platform.backend.game.order.infrastructure.persistence;

import be.kdg.ipj3.platform.backend.game.common.domain.UserId;
import be.kdg.ipj3.platform.backend.game.gameregistry.domain.game.GameId;
import be.kdg.ipj3.platform.backend.game.order.domain.Order;
import be.kdg.ipj3.platform.backend.game.order.domain.OrderId;
import be.kdg.ipj3.platform.backend.game.order.domain.OrderRepository;
import be.kdg.ipj3.platform.backend.game.order.domain.OrderStatus;
import be.kdg.ipj3.platform.backend.game.order.infrastructure.persistence.jpa.JpaOrderEntity;
import be.kdg.ipj3.platform.backend.game.order.infrastructure.persistence.jpa.JpaOrderRepository;
import be.kdg.ipj3.platform.backend.user.friend.domain.friendrequest.FriendRequest;
import be.kdg.ipj3.platform.backend.user.friend.domain.friendrequest.FriendRequestRepository;
import be.kdg.ipj3.platform.backend.user.friend.domain.friendrequest.FriendRequestStatus;
import be.kdg.ipj3.platform.backend.user.friend.infrastructure.persistence.friendrequest.jpa.JpaFriendRequestEntity;
import be.kdg.ipj3.platform.backend.user.friend.infrastructure.persistence.friendrequest.jpa.JpaFriendRequestRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public class DbOrderRepository implements OrderRepository {

    private final JpaOrderRepository jpaOrderRepository;

    public DbOrderRepository(JpaOrderRepository jpaOrderRepository) {
        this.jpaOrderRepository = jpaOrderRepository;
    }

    @Override
    public void save(Order order) {
        JpaOrderEntity jpaOrderEntity = JpaOrderEntity.fromDomain(order);
        this.jpaOrderRepository.save(jpaOrderEntity);
    }

    @Override
    public Optional<Order> findById(OrderId orderId) {
        return this.jpaOrderRepository.findById(orderId.id())
                .map(JpaOrderEntity::toDomain);
    }

    @Override
    public List<Order> findByUserId(be.kdg.ipj3.platform.backend.game.common.domain.UserId userId) {
        return this.jpaOrderRepository.findByUserId(userId.id())
                .stream().map(JpaOrderEntity::toDomain).toList();
    }

    @Override
    public List<Order> findByUserIdAndGameId(UserId userId, GameId gameId) {
        return this.jpaOrderRepository.findByUserIdAndGameId(userId.id(), gameId.value())
                .stream().map(JpaOrderEntity::toDomain).toList();
    }

    @Override
    public List<Order> findByUserIdAndGameIdAndOrderStatus(UserId userId, GameId gameId, OrderStatus orderStatus) {
        return this.jpaOrderRepository.findByUserIdAndGameIdAndStatus(userId.id(), gameId.value(), orderStatus)
                .stream().map(JpaOrderEntity::toDomain).toList();
    }
}
