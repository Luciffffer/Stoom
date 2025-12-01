package be.kdg.ipj3.platform.backend.game.order.api;

import be.kdg.ipj3.platform.backend.common.api.security.AuthenticatedUserProvider;
import be.kdg.ipj3.platform.backend.common.domain.exception.ForbiddenException;
import be.kdg.ipj3.platform.backend.game.common.domain.UserId;
import be.kdg.ipj3.platform.backend.game.gameregistry.domain.game.GameId;
import be.kdg.ipj3.platform.backend.game.order.api.dtos.CreateOrderDto;
import be.kdg.ipj3.platform.backend.game.order.api.dtos.OrderDto;
import be.kdg.ipj3.platform.backend.game.order.application.OrderService;
import be.kdg.ipj3.platform.backend.game.order.domain.Order;
import be.kdg.ipj3.platform.backend.game.order.domain.OrderId;
import be.kdg.ipj3.platform.backend.user.friend.application.dtos.FriendDto;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/orders")
public class OrderRestController {

    private final OrderService orderService;
    private final AuthenticatedUserProvider authenticatedUserProvider;


    public OrderRestController(OrderService orderService, AuthenticatedUserProvider authenticatedUserProvider) {
        this.orderService = orderService;
        this.authenticatedUserProvider = authenticatedUserProvider;
    }


    @GetMapping
    public List<OrderDto> getOrders() {
        final UserId authenticatedUserId = new UserId(authenticatedUserProvider.getUserId());

        return orderService.findByUserId(authenticatedUserId)
                .stream()
                .map(OrderDto::from)
                .toList();
    }

    @GetMapping("/{orderId}")
    public OrderDto getOrderById(@PathVariable UUID orderId) {
        final UserId authenticatedUserId = new UserId(authenticatedUserProvider.getUserId());

        Order order = orderService.GetOrderOfUser(new OrderId(orderId), authenticatedUserId);

        return OrderDto.from(order);
    }


    @PostMapping
    public OrderDto createOrder(@RequestBody CreateOrderDto request) {
        final UserId authenticatedUserId = new UserId(authenticatedUserProvider.getUserId());

        var order = orderService.create(
                authenticatedUserId,
                new GameId(request.gameId())
        );
        return OrderDto.from(order);
    }
}
