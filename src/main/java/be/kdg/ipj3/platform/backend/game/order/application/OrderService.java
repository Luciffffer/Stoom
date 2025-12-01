package be.kdg.ipj3.platform.backend.game.order.application;

import be.kdg.ipj3.platform.backend.common.domain.exception.ForbiddenException;
import be.kdg.ipj3.platform.backend.common.domain.exception.NotFoundException;
import be.kdg.ipj3.platform.backend.game.common.domain.Money;
import be.kdg.ipj3.platform.backend.game.common.domain.UserId;
import be.kdg.ipj3.platform.backend.game.gameregistry.application.game.GameRegistryService;
import be.kdg.ipj3.platform.backend.game.gameregistry.domain.game.Game;
import be.kdg.ipj3.platform.backend.game.gameregistry.domain.game.GameId;
import be.kdg.ipj3.platform.backend.game.order.domain.Order;
import be.kdg.ipj3.platform.backend.game.order.domain.OrderId;
import be.kdg.ipj3.platform.backend.game.order.domain.OrderRepository;
import be.kdg.ipj3.platform.backend.game.order.domain.OrderStatus;
import be.kdg.ipj3.platform.backend.game.order.domain.exception.UserAlreadyOwnsGameException;
import jakarta.transaction.Transactional;
import org.springframework.stereotype.Service;

import java.util.List;

@Transactional
@Service
public class OrderService {

    private final OrderRepository orderRepository;
    private final GameRegistryService gameRegistryService;

    public OrderService(OrderRepository orderRepository, GameRegistryService gameRegistryService) {
        this.orderRepository = orderRepository;
        this.gameRegistryService = gameRegistryService;
    }

    public Order GetOrderOfUser(OrderId orderId, UserId authenticatedUserId) {
       Order order =  orderRepository.findById(orderId)
                .orElseThrow(() -> new NotFoundException("Order with id " + orderId + " not found"));

        if(!order.getUserId().equals(authenticatedUserId)){
            throw new ForbiddenException("You can only view your own orders");
        }

        return order;

    }

    public List<Order> findByUserId(UserId userId){
        return orderRepository.findByUserId(userId);
    }

    public boolean doesUserOwnGame(UserId userId, GameId gameId) {
        return !orderRepository.findByUserIdAndGameIdAndOrderStatus(userId, gameId, OrderStatus.PAID).isEmpty();
    }

    public Order create(final UserId userId, final GameId gameId) {
        // retrieve game
        final Game game = gameRegistryService.getById(gameId);
        final Money priceAtPurchase = game.getGameInformation().price();

        // check if user already purchased the game
        if (!orderRepository.findByUserIdAndGameIdAndOrderStatus(userId, gameId, OrderStatus.PAID).isEmpty()) {
            throw new UserAlreadyOwnsGameException(userId, gameId);
        }

        // create order
        final Order order = Order.place(userId, gameId, priceAtPurchase);
        orderRepository.save(order);
        return order;
    }
}
