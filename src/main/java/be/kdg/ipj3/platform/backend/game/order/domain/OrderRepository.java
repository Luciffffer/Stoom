package be.kdg.ipj3.platform.backend.game.order.domain;

import be.kdg.ipj3.platform.backend.game.internalapi.GameId;
import be.kdg.ipj3.platform.backend.user.internalapi.UserId;

import java.util.List;
import java.util.Optional;

public interface OrderRepository {
    void save(Order order);
    Optional<Order> findById(OrderId orderId);
    List<Order> findByUserId(UserId userId);
    List<Order> findByUserIdAndGameId(UserId userId, GameId gameId);
    List<Order> findByUserIdAndGameIdAndOrderStatus(UserId userId, GameId gameId, OrderStatus orderStatus);
    List<Order> findByUserAndOrderStatus(UserId userId, OrderStatus orderStatus);

}
