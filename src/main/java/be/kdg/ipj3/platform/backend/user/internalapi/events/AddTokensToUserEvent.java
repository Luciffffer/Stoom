package be.kdg.ipj3.platform.backend.user.internalapi.events;

import be.kdg.ipj3.platform.backend.user.internalapi.UserId;

public class AddTokensToUserEvent {
    private final UserId userId;
    private final int amount;

    public AddTokensToUserEvent(UserId userId, int amount) {
        this.userId = userId;
        this.amount = amount;
    }

    public int getAmount() {
        return amount;
    }

    public UserId getUserId() {
        return userId;
    }
}