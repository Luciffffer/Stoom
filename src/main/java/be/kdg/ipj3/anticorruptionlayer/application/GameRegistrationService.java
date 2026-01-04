package be.kdg.ipj3.anticorruptionlayer.application;

import be.kdg.ipj3.anticorruptionlayer.domain.gameregistration.Achievement;
import be.kdg.ipj3.anticorruptionlayer.domain.gameregistration.GameRegistration;
import be.kdg.ipj3.anticorruptionlayer.domain.gameregistration.GameRegistrationId;
import be.kdg.ipj3.anticorruptionlayer.domain.gameregistration.GameRegistrationRepository;
import be.kdg.ipj3.anticorruptionlayer.domain.exception.ServiceUnavailableException;
import be.kdg.ipj3.anticorruptionlayer.infrastructure.client.platform.PlatformClient;
import be.kdg.ipj3.anticorruptionlayer.infrastructure.client.platform.dto.AchievementDto;
import be.kdg.ipj3.anticorruptionlayer.infrastructure.client.platform.dto.GameSpecsDto;
import be.kdg.ipj3.anticorruptionlayer.infrastructure.client.platform.dto.RegistrationRequestDto;
import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import io.github.resilience4j.retry.annotation.Retry;
import jakarta.transaction.Transactional;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;

@Transactional
@Service
public class GameRegistrationService {
    private static final Logger logger = LoggerFactory.getLogger(GameRegistrationService.class);
    private final PlatformClient platformClient;
    private final GameRegistrationRepository gameRegistrationRepository;

    @Value("${service.platform.registration.baseUrl}")
    private String baseUrl;

    @Value("${service.game-server.frontend-url}")
    private String frontendMountUrl;

    @Value("${service.platform.registration.healthCheckUrl}")
    private String healthCheckUrl;

    @Value("${service.platform.registration.version}")
    private String version;

    @Value("${service.platform.registration.gameId}")
    private String gameId;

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

    @Transactional
    @Retry(name = "gameRegistrationService")
    @CircuitBreaker(name = "gameRegistrationService", fallbackMethod = "registerGameFallback")
    public void registerGame(GameRegistrationId registrationId, Timestamp timestamp, String pictureUrl, List<Achievement> achievements) {

        if (gameRegistrationRepository.findById(registrationId).isPresent()) {
            logger.info("Game registration with ID {} already exists. Skipping registration.", registrationId);
            return;
        }

        var request = new RegistrationRequestDto(
                gameId,
                baseUrl,
                healthCheckUrl,
                frontendMountUrl,
                Integer.parseInt(version),
                RegistrationRequestDto.MultiplayerType.LOCAL,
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
                "Standard Chess Rules. Castling or en passant is not possible.");

        platformClient.registerService(request);

        var registration = GameRegistration.create(registrationId, achievements, timestamp, pictureUrl);
        gameRegistrationRepository.save(registration);
        logger.info("Game registration with ID {} saved to repository.", registrationId);
    }

    public void registerGameFallback(GameRegistrationId registrationId, Timestamp timestamp, String pictureUrl, List<Achievement> achievements, Throwable throwable) {
        logger.warn("Failed to register game with ID {} after retries. Error: {}", registrationId, throwable.getMessage());
        throw new ServiceUnavailableException("Platform Service", throwable);
    }

    public static GameSpecsDto getInitialGameSpecs() {
        return INITIAL_GAME_SPECS;
    }


}