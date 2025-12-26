package be.kdg.ipj3.anticorruptionlayer.infrastructure.messaging;

import be.kdg.ipj3.anticorruptionlayer.application.GameRegistrationService;
import be.kdg.ipj3.anticorruptionlayer.domain.game.Game;
import be.kdg.ipj3.anticorruptionlayer.infrastructure.adapter.GameMessageToDomainMapper;
import be.kdg.ipj3.anticorruptionlayer.infrastructure.messaging.messages.GameRegisteredMessage;
import org.springframework.stereotype.Component;

@Component
public class GameRegisteredEventHandler {
    private final GameRegistrationService gameRegistrationService;
    private final GameMessageToDomainMapper mapper;

    public GameRegisteredEventHandler(GameRegistrationService gameRegistrationService, GameMessageToDomainMapper mapper) {
        this.gameRegistrationService = gameRegistrationService;
        this.mapper = mapper;
    }

    public void handleGameRegistered(GameRegisteredMessage message) {
        Game game = mapper.toDomain(message);
        gameRegistrationService.registerGame(game);
    }
}
