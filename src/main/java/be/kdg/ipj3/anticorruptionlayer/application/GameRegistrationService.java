package be.kdg.ipj3.anticorruptionlayer.application;

import be.kdg.ipj3.anticorruptionlayer.infrastructure.client.platform.dto.AchievementDto;
import be.kdg.ipj3.anticorruptionlayer.infrastructure.client.platform.dto.AiBotDto;
import be.kdg.ipj3.anticorruptionlayer.infrastructure.client.platform.dto.GameSpecsDto;
import be.kdg.ipj3.anticorruptionlayer.infrastructure.client.platform.dto.RegistrationRequest;
import be.kdg.ipj3.anticorruptionlayer.infrastructure.messaging.messages.GameRegisteredMessage;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

@Service
public class GameRegistrationService {

    @Value("${service.platform.registration.version}")
    private String version;

    @Value("${service.platform.registration.baseUrl}")
    private String baseUrl;

    @Value("${service.platform.registration.healthCheckUrl}")
    private String healthCheckUrl;

    private static final GameSpecsDto INITIAL_GAME_SPECS = new GameSpecsDto(
            "Kdg Chess",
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

    private final be.kdg.ipj3.anticorruptionlayer.infrastructure.client.platform.PlatformClient platformClient;

    public GameRegistrationService(be.kdg.ipj3.anticorruptionlayer.infrastructure.client.platform.PlatformClient platformClient) {
        this.platformClient = platformClient;
    }

    public void registerGame(GameRegisteredMessage message) {

        System.out.println("WHY NO WORK DOG");

        var achievements = message.availableAchievements();

        var newAchievements = achievements.stream().map(a -> new AchievementDto(a.code(), a.code(), a.description(), "https://cdn-icons-png.flaticon.com/512/1378/1378582.png")).toList();

        var request = new RegistrationRequest(
                "blitz-chess",
                baseUrl,
                healthCheckUrl,
                message.frontendUrl(),
                Integer.parseInt(version),
                new GameSpecsDto(
                        INITIAL_GAME_SPECS.title(),
                        INITIAL_GAME_SPECS.description(),
                        INITIAL_GAME_SPECS.publisher(),
                        INITIAL_GAME_SPECS.categories(),
                        INITIAL_GAME_SPECS.playerCount(),
                        this.baseUrl + "/header.jpg",
                        this.baseUrl + "/header.jpg",
                        new ArrayList<>(
                                List.of(
                                        this.baseUrl + "/header.jpg",
                                        this.baseUrl + "/header.jpg"
                                )
                        ),
                        INITIAL_GAME_SPECS.price()
                ),
                newAchievements,
                new ArrayList<AiBotDto>(),
                "Standard chess rules apply."
        );
        platformClient.registerService(request);
    }
}
