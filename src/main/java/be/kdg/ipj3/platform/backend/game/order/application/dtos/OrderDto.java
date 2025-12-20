package be.kdg.ipj3.platform.backend.game.order.application.dtos;

import be.kdg.ipj3.platform.backend.game.order.domain.Order;
import be.kdg.ipj3.platform.backend.game.order.domain.OrderStatus;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

public record OrderDto(
        UUID orderId,
        UUID userId,
        String gameId,
        OrderStatus status,
        LocalDateTime orderPlaced,
        BigDecimal priceAtPurchase,
        LocalDateTime paidAt,
        BigDecimal amountPaid,
        String checkoutSession
) {


    public static OrderDto from(Order order) {
        return new OrderDto(
                order.getId().id(),
                order.getUserId().id(),
                order.getGameId().value(),
                order.getOrderStatus(),
                order.getOrderPlaced(),
                order.getPriceAtPurchase().amount(),
                order.getPaidAt(),
                order.getAmountPaid() != null
                        ? order.getAmountPaid().amount()
                        : null,
                order.getCheckoutSession()
        );
    }
}
