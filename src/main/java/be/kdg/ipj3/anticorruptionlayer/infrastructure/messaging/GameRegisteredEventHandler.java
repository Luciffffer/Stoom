package be.kdg.ipj3.anticorruptionlayer.infrastructure.messaging;

import be.kdg.ipj3.anticorruptionlayer.application.GameRegistrationService;
import be.kdg.ipj3.anticorruptionlayer.domain.GameRegistrationId;
import be.kdg.ipj3.anticorruptionlayer.domain.Achievement;
import be.kdg.ipj3.anticorruptionlayer.domain.AchievementId;
import be.kdg.ipj3.anticorruptionlayer.infrastructure.messaging.messages.GameRegisteredMessage;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class GameRegisteredEventHandler {
    private final GameRegistrationService gameRegistrationService;

    @Value("${service.platform.registration.baseUrl}")
    private String baseUrl;

    private static final org.slf4j.Logger log = org.slf4j.LoggerFactory.getLogger(GameRegisteredEventHandler.class);

    public GameRegisteredEventHandler(GameRegistrationService gameRegistrationService) {
        this.gameRegistrationService = gameRegistrationService;
    }

    public void handleGameRegistered(GameRegisteredMessage message) {
        if (message.registrationId() == null || message.availableAchievements() == null) {
            log.error("Received incomplete or invalid data from message broker for game registration. Incompatible data identified.");
            return;
        }

        List<Achievement> achievements = message.availableAchievements().stream()
                .map(dto -> new Achievement(
                        new AchievementId(dto.code()),
                        formatAchievementName(dto.code()),
                        dto.description(),
                        baseUrl + "/default-achievement.png"
                ))
                .toList();

        gameRegistrationService.registerGame(
                new GameRegistrationId(message.registrationId()),
                message.frontendUrl(),
                message.timestamp(),
                message.pictureUrl(),
                achievements);
    }

    private String formatAchievementName(String code) {
        String rawCode = code.replace("_", " ").toLowerCase();
        return rawCode.substring(0, 1).toUpperCase() + rawCode.substring(1);
    }
}