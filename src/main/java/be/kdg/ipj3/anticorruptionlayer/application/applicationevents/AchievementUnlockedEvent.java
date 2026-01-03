package be.kdg.ipj3.anticorruptionlayer.application.applicationevents;

import be.kdg.ipj3.anticorruptionlayer.domain.gameregistration.AchievementId;
import be.kdg.ipj3.anticorruptionlayer.domain.match.UserId;

import java.sql.Timestamp;

public record AchievementUnlockedEvent(AchievementId achievementId, UserId userId, Timestamp unlockedAt) {
}