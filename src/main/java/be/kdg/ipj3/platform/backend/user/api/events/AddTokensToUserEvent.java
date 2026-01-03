package be.kdg.ipj3.platform.backend.user.api.events;

import be.kdg.ipj3.platform.backend.user.api.UserId;

public record AddTokensToUserEvent(UserId userId, int amount) {
}