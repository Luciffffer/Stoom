package be.kdg.ipj3.platform.backend.game.order.application.dtos;

import be.kdg.ipj3.platform.backend.common.infrastructure.files.PublicFileManager;
import be.kdg.ipj3.platform.backend.game.gameregistry.domain.game.Game;
import be.kdg.ipj3.platform.backend.game.order.domain.Order;
import be.kdg.ipj3.platform.backend.game.order.domain.OrderStatus;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

public record OrderDto(
        UUID orderId,
        UUID userId,
        String gameId,
        String gameTitle,
        String gameCoverImageUrl,
        String gameDescription,
        OrderStatus status,
        LocalDateTime orderPlaced,
        BigDecimal priceAtPurchase,
        LocalDateTime paidAt,
        BigDecimal amountPaid,
        String checkoutSession
) {


    public static OrderDto from(
            Order order,
            Game game,
            PublicFileManager publicFileManager
    ) {
        return new OrderDto(
                order.getId().id(),
                order.getUserId().id(),
                order.getGameId().value(),

                game != null
                        ? game.getGameInformation().title()
                        : null,

                game != null
                        ? publicFileManager.getPublicUrl(
                        game.getGameInformation().imageAssets().coverImagePath()
                )
                        : null,

                game != null
                        ? game.getGameInformation().description()
                        : null,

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
