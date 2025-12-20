package be.kdg.ipj3.platform.backend.game.order.infrastructure.persistence.jpa;

import be.kdg.ipj3.platform.backend.game.common.domain.Money;
import be.kdg.ipj3.platform.backend.game.common.domain.UserId;
import be.kdg.ipj3.platform.backend.game.gameregistry.domain.game.GameId;
import be.kdg.ipj3.platform.backend.game.order.domain.Order;
import be.kdg.ipj3.platform.backend.game.order.domain.OrderId;
import be.kdg.ipj3.platform.backend.game.order.domain.OrderStatus;
import be.kdg.ipj3.platform.backend.user.friend.domain.friendrequest.FriendRequest;
import be.kdg.ipj3.platform.backend.user.friend.domain.friendrequest.FriendRequestId;
import be.kdg.ipj3.platform.backend.user.friend.domain.friendrequest.FriendRequestStatus;
import jakarta.persistence.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "orders")
public class JpaOrderEntity {



    @Id
    private UUID id;

    @Column(nullable = false)
    private UUID userId;

    @Column(nullable = false)
    private String gameId;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private OrderStatus status;

    @Column(nullable = false)
    private LocalDateTime orderPlaced;

    @Column(nullable = false)
    private BigDecimal priceAtPurchase;

    @Column
    private LocalDateTime paidAt;

    @Column
    private BigDecimal amountPaid;

    @Column(length = 512)
    private String checkoutSession;

    protected JpaOrderEntity() {} // Required by JPA

    public JpaOrderEntity(
            UUID id,
            UUID userId,
            String gameId,
            OrderStatus status,
            LocalDateTime orderPlaced,
            BigDecimal priceAtPurchase,
            LocalDateTime paidAt,
            BigDecimal amountPaid,
            String checkoutSession
    ) {
        this.id = id;
        this.userId = userId;
        this.gameId = gameId;
        this.status = status;
        this.orderPlaced = orderPlaced;
        this.priceAtPurchase = priceAtPurchase;
        this.paidAt = paidAt;
        this.amountPaid = amountPaid;
        this.checkoutSession = checkoutSession;
    }

    public static JpaOrderEntity fromDomain(Order order) {
        return new JpaOrderEntity(
                order.getId().id(),
                order.getUserId().id(),
                order.getGameId().value(),
                order.getOrderStatus(),
                order.getOrderPlaced(),
                order.getPriceAtPurchase().amount(),
                order.getPaidAt(),
                order.getAmountPaid() != null ? order.getAmountPaid().amount() : null,
                order.getCheckoutSession()
        );
    }

    public Order toDomain() {
        return new Order(
                new OrderId(id),
                new UserId(userId),
                new GameId(gameId),
                status,
                orderPlaced,
                new Money(priceAtPurchase),
                paidAt,
                new Money(amountPaid),
                checkoutSession
        );
    }
}