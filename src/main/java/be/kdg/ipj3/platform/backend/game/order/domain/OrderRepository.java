package be.kdg.ipj3.platform.backend.game.order.domain;

import be.kdg.ipj3.platform.backend.game.common.domain.UserId;
import be.kdg.ipj3.platform.backend.game.gameregistry.domain.game.GameId;
import be.kdg.ipj3.platform.backend.user.friend.domain.friendrequest.FriendRequest;
import be.kdg.ipj3.platform.backend.user.friend.domain.friendrequest.FriendRequestStatus;

import java.util.List;
import java.util.Optional;

public interface OrderRepository {
    void save(Order order);
    Optional<Order> findById(OrderId orderId);
    List<Order> findByUserId(UserId userId);
    List<Order> findByUserIdAndGameId(UserId userId, GameId gameId);
    List<Order> findByUserIdAndGameIdAndOrderStatus(UserId userId, GameId gameId, OrderStatus orderStatus);
}
