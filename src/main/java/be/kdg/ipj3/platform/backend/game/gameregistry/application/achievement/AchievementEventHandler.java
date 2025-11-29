package be.kdg.ipj3.platform.backend.game.gameregistry.application.achievement;

import be.kdg.ipj3.messages.AchievementUnlockedMessage;

public interface AchievementEventHandler {
    void handleAchievementUnlocked(AchievementUnlockedMessage message);
}
