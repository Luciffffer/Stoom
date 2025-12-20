package be.kdg.ipj3.platform.backend.game.order.domain;

import be.kdg.ipj3.platform.backend.game.common.domain.Money;
import be.kdg.ipj3.platform.backend.game.common.domain.UserId;
import be.kdg.ipj3.platform.backend.game.gameregistry.domain.game.GameId;

import java.time.LocalDateTime;

public class Order {

    private final OrderId id;

    private final UserId userId;

    private final GameId gameId;

    private OrderStatus orderStatus;

    private final LocalDateTime orderPlaced;
    private final Money priceAtPurchase;

    private  LocalDateTime paidAt;
    private  Money amountPaid;

    private String checkoutSession;


    public Order(OrderId id, UserId userId, GameId gameId, OrderStatus orderStatus, LocalDateTime orderPlaced, Money priceAtPurchase, LocalDateTime paidAt, Money amountPaid, String checkoutSession) {
        this.id = id;
        this.userId = userId;
        this.gameId = gameId;
        this.orderStatus = orderStatus;
        this.orderPlaced = orderPlaced;
        this.priceAtPurchase = priceAtPurchase;
        this.paidAt = paidAt;
        this.amountPaid = amountPaid;
        this.checkoutSession = checkoutSession;
    }

    public static Order place(final UserId userId, final GameId gameId, final Money priceAtPurchase ) {
         return new Order(OrderId.create(), userId, gameId, OrderStatus.PENDING, LocalDateTime.now(), priceAtPurchase, null, null, null);
    }

    public void markAsPaid(final Money amountPaid) {
        if(this.orderStatus != orderStatus.PENDING){
            throw new IllegalStateException("Only PENDING orders can be marked as PAID");
        }
        this.amountPaid = amountPaid;
        this.paidAt = LocalDateTime.now();
        this.orderStatus = orderStatus.PAID;
    }

    public void markAsFailed() {
        if(this.orderStatus != orderStatus.PENDING){
            throw new IllegalStateException("Only PENDING orders can be marked as FAILED");
        }
        this.orderStatus = orderStatus.FAILED;
    }

    public void markAsCancelled() {
        if(this.orderStatus != orderStatus.PENDING){
            throw new IllegalStateException("Only PENDING orders can be marked as CANCELED");
        }
        this.orderStatus = orderStatus.CANCELED;
    }

    public void updateCheckoutSession(String checkoutSession) {
        this.checkoutSession = checkoutSession;
    }

    public Money getAmountPaid() { return amountPaid; }

    public GameId getGameId() { return gameId;}

    public OrderId getId() {return id; }

    public LocalDateTime getOrderPlaced() { return orderPlaced; }

    public OrderStatus getOrderStatus() { return orderStatus; }

    public LocalDateTime getPaidAt() { return paidAt; }

    public Money getPriceAtPurchase() { return priceAtPurchase; }

    public UserId getUserId() { return userId; }

    public String getCheckoutSession() { return checkoutSession; }
}
