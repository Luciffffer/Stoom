package be.kdg.ipj3.anticorruptionlayer.application;

import be.kdg.ipj3.anticorruptionlayer.domain.game.Game;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

@Service
public class GameRegistrationService {
    private static final Logger logger = LoggerFactory.getLogger(GameRegistrationService.class);
    private final GamePlatformService gamePlatformService;

    public GameRegistrationService(GamePlatformService gamePlatformService) {
        this.gamePlatformService = gamePlatformService;
    }

    public void registerGame(Game game) {
        logger.info("Registering game: {}", game.getGameId());
        
        gamePlatformService.register(game);
        
        logger.info("Successfully registered game: {}", game.getGameId());
    }
}
