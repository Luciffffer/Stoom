package be.kdg.ipj3.platform.backend.user.api.events;

import be.kdg.ipj3.platform.backend.user.api.UserId;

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