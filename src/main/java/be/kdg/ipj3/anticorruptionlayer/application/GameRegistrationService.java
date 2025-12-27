package be.kdg.ipj3.anticorruptionlayer.application;

import be.kdg.ipj3.anticorruptionlayer.domain.Achievement;
import be.kdg.ipj3.anticorruptionlayer.domain.GameRegistration;
import be.kdg.ipj3.anticorruptionlayer.domain.GameRegistrationId;
import be.kdg.ipj3.anticorruptionlayer.domain.GameRegistrationRepository;
import be.kdg.ipj3.anticorruptionlayer.infrastructure.client.platform.PlatformClient;
import be.kdg.ipj3.anticorruptionlayer.infrastructure.client.platform.dto.AchievementDto;
import be.kdg.ipj3.anticorruptionlayer.infrastructure.client.platform.dto.GameSpecsDto;
import be.kdg.ipj3.anticorruptionlayer.infrastructure.client.platform.dto.RegistrationRequest;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;

@Service
public class GameRegistrationService {
    private static final Logger logger = LoggerFactory.getLogger(GameRegistrationService.class);
    private final PlatformClient platformClient;
    private final GameRegistrationRepository gameRegistrationRepository;

    @Value("${service.platform.registration.baseUrl}")
    private String baseUrl;

    @Value("${service.platform.registration.healthCheckUrl}")
    private String healthCheckUrl;

    @Value("${service.platform.registration.version}")
    private String version;

    private static final GameSpecsDto INITIAL_GAME_SPECS = new GameSpecsDto(
            "KdG Chess",
            "Immerse yourself in a sleek and intuitive online chess experience where players of all skill levels can challenge opponents " +
                    "from around the world, sharpen their strategy against adaptive AI, and explore a variety of game modes—from rapid matches to deep, " +
                    "contemplative classics—all within a clean interface that makes every move seamless, engaging, and endlessly replayable.",
            "Karel de Grote Hogeschool",
            new ArrayList<>(
                    List.of("1v1", "Strategy", "Competitive", "Fast-Paced")
            ),
            2,
            null,
            null,
            null,
            BigDecimal.valueOf(124.99)
    );

    public GameRegistrationService(PlatformClient platformClient, GameRegistrationRepository gameRegistrationRepository) {
        this.platformClient = platformClient;
        this.gameRegistrationRepository = gameRegistrationRepository;
    }

    public void registerGame(GameRegistrationId registrationId, String frontendUrl, Timestamp timestamp, String pictureUrl, List<Achievement> achievements) {

        if (gameRegistrationRepository.findById(registrationId).isPresent()) {
            logger.warn("Game registration with ID {} already exists. Skipping registration.", registrationId);
            return;
        }

        var registration = GameRegistration.create(registrationId, frontendUrl, achievements, timestamp, pictureUrl);
        gameRegistrationRepository.save(registration);
        logger.info("Game registration with ID {} saved to repository.", registrationId);

        var request = new RegistrationRequest(
                registrationId.value().toString(),
                baseUrl,
                healthCheckUrl,
                frontendUrl,
                Integer.parseInt(version),
                new GameSpecsDto(
                        INITIAL_GAME_SPECS.title(),
                        INITIAL_GAME_SPECS.description(),
                        INITIAL_GAME_SPECS.publisher(),
                        INITIAL_GAME_SPECS.categories(),
                        INITIAL_GAME_SPECS.playerCount(),
                        baseUrl + "/kdg-chess-cover.jpg",
                        baseUrl + "/kdg-chess-header.jpg",
                        new ArrayList<>(
                                List.of(
                                        this.baseUrl + "/screenshots/kdg-chess-screenshot-1.jpg",
                                        this.baseUrl + "/screenshots/kdg-chess-screenshot-2.jpg"
                                )
                        ),
                        INITIAL_GAME_SPECS.price()
                ),
                achievements.stream()
                        .map(AchievementDto::fromDomain)
                        .toList(),
                List.of(), // Empty list because no AI bots supported
                "Standard Chess Rules"
        );

        platformClient.registerService(request);
    }
}