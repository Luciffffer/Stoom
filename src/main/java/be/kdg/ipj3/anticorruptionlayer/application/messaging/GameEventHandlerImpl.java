package be.kdg.ipj3.anticorruptionlayer.application.messaging;

import be.kdg.ipj3.anticorruptionlayer.application.GameRegistrationService;
import be.kdg.ipj3.anticorruptionlayer.domain.gameregistration.GameRegistrationId;
import be.kdg.ipj3.anticorruptionlayer.domain.gameregistration.Achievement;
import org.springframework.stereotype.Component;

import java.sql.Timestamp;
import java.util.List;

@Component
public class GameEventHandlerImpl implements GameEventHandler {
    private final GameRegistrationService gameRegistrationService;

    public GameEventHandlerImpl(GameRegistrationService gameRegistrationService) {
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

