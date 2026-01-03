package be.kdg.ipj3.platform.backend.game.api.events;

import be.kdg.ipj3.platform.backend.common.domain.DomainEvent;

import java.util.UUID;

public class GameAddedToLibraryEvent extends DomainEvent {

    private final UUID userId;
    private final String gameId;
    private final String gameName;
    private final UUID orderId;

    public GameAddedToLibraryEvent(
            final UUID userId,
            final String gameId,
            final String gameName,
            final UUID orderId) {
        super();
        this.userId = userId;
        this.gameId = gameId;
        this.gameName = gameName;
        this.orderId = orderId;
    }

    public UUID getUserId() {
        return userId;
    }

    public String getGameId() {
        return gameId;
    }

    public String getGameName() {
        return gameName;
    }

    public UUID getOrderId() {
        return orderId;
    }
}
