package be.kdg.ipj3.anticorruptionlayer.application.messaging;

import be.kdg.ipj3.anticorruptionlayer.application.GameRegistrationService;
import be.kdg.ipj3.anticorruptionlayer.domain.gameregistration.GameRegistrationId;
import be.kdg.ipj3.anticorruptionlayer.domain.gameregistration.Achievement;
import be.kdg.ipj3.anticorruptionlayer.domain.gameregistration.AchievementId;
import be.kdg.ipj3.anticorruptionlayer.infrastructure.messaging.messages.GameRegisteredMessage;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.sql.Timestamp;
import java.util.List;

@Component
public class GameRegisteredEventHandlerImpl implements GameRegisteredEventHandler {
    private final GameRegistrationService gameRegistrationService;

    @Value("${service.platform.registration.baseUrl}")
    private String baseUrl;

    private static final org.slf4j.Logger log = org.slf4j.LoggerFactory.getLogger(GameRegisteredEventHandlerImpl.class);

    public GameRegisteredEventHandlerImpl(GameRegistrationService gameRegistrationService) {
        this.gameRegistrationService = gameRegistrationService;
    }

    @Override
    public void handleGameRegistered(GameRegistrationId registrationId, Timestamp timestamp, String pictureUrl, List<Achievement> achievements) {

        gameRegistrationService.registerGame(
                registrationId,
                timestamp,
                pictureUrl,
                achievements);

    }

}

