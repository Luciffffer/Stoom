package be.kdg.ipj3.anticorruptionlayer.application;

import be.kdg.ipj3.anticorruptionlayer.infrastructure.messaging.messages.GameRegisteredMessage;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.stereotype.Component;

@Component
public class GameRegisteredEventHandler {
    private static final Logger log = LogManager.getLogger(GameRegisteredEventHandler.class);
    private final GameRegistrationService gameRegistrationService;

    public GameRegisteredEventHandler(GameRegistrationService gameRegistrationService) {
        this.gameRegistrationService = gameRegistrationService;
    }

    public void handleGameRegistered(GameRegisteredMessage message) {

        gameRegistrationService.registerGame(message);
        // Implementation goes here
    }

}
