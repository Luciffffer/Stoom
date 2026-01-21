package be.kdg.ipj3.chess.backend.infrastructure.config.commandlinerunners;

import be.kdg.ipj3.chess.backend.domain.achievement.AchievementRepository;
import be.kdg.ipj3.chess.backend.domain.aibot.AiBotRepository;
import be.kdg.ipj3.chess.backend.infrastructure.client.RegistrationClient;
import be.kdg.ipj3.chess.backend.infrastructure.client.dto.AchievementDto;
import be.kdg.ipj3.chess.backend.infrastructure.client.dto.AiBotDto;
import be.kdg.ipj3.chess.backend.infrastructure.client.dto.GameSpecsDto;
import be.kdg.ipj3.chess.backend.infrastructure.client.dto.RegistrationRequest;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

@Component
@Order(3) // run after achievements and ai bots are loaded
public class ServiceRegistration implements CommandLineRunner {

    private final Logger log = LoggerFactory.getLogger(ServiceRegistration.class);

    private final RegistrationClient registrationClient;
    private final AchievementRepository achievements;
    private final AiBotRepository aiBots;

    private static final String GAME_ID = "blitz-chess";

    private static final String GAME_RULES = """
            Standard chess rules apply. Players alternate turns moving one piece at a time with the objective of checkmating the opponent's king. 
            Special moves such as castling, en passant, and pawn promotion are included. The game supports blitz time control of 5 minutes. 
            There are no draws by agreement; stalemate and threefold repetition rules are enforced automatically. Players can resign at any time.
            There are 4 supported AI difficulty levels: Easy, Medium, Hard, and Impossible. Players can also play against other human opponents.
            """;

    @Value("${service.registration.version}")
    private String version;

    @Value("${service.registration.baseUrl}")
    private String baseUrl;

    @Value("${service.registration.healthCheckUrl}")
    private String healthCheckUrl;

    @Value("${service.registration.required}")
    private boolean registrationRequired;

    @Value("${service.registration.frontendMountUrl}")
    private String frontendMountUrl;

    private static final GameSpecsDto INITIAL_GAME_SPECS = new GameSpecsDto(
            "Blitz Chess",
            "Immerse yourself in a sleek and intuitive online chess experience where players of all skill levels can challenge opponents " +
                    "from around the world, sharpen their strategy against adaptive AI, and explore a variety of game modes—from rapid matches to deep, " +
                    "contemplative classics—all within a clean interface that makes every move seamless, engaging, and endlessly replayable.",
            "Stoom",
            List.of("1v1", "Strategy", "Competitive", "Fast-Paced"),
            2,
            null,
            null,
            null,
            BigDecimal.valueOf(1.99)
    );

    public ServiceRegistration(
            final RegistrationClient registrationClient,
            final AchievementRepository achievements,
            final AiBotRepository aiBots
    ) {
        this.registrationClient = registrationClient;
        this.achievements = achievements;
        this.aiBots = aiBots;
    }

    @Override
    public void run(String... args) throws Exception {
        if (!registrationRequired) {
            log.info("Service registration is disabled.");
            return;
        }
        registerService();
    }

    public void registerService() {

        // Fetch achievements
        var allAchievements = achievements.findAll();

        System.out.println("achievements to register:");
        for (var a : allAchievements) {
            System.out.println(" - " + a.toString());
        }

        // Fetch AI bots
        var allAiBots = aiBots.findAll();

        try {
            log.info("Starting registration service...");
            var request = new RegistrationRequest(
                    GAME_ID,
                    baseUrl,
                    healthCheckUrl,
                    frontendMountUrl,
                    Integer.parseInt(version),
                    new GameSpecsDto(
                            INITIAL_GAME_SPECS.title(),
                            INITIAL_GAME_SPECS.description(),
                            INITIAL_GAME_SPECS.publisher(),
                            INITIAL_GAME_SPECS.categories(),
                            INITIAL_GAME_SPECS.playerCount(),
                            this.baseUrl + "/chess-cover.png",
                            this.baseUrl + "/chess-banner.png",
                            new ArrayList<>(
                                    List.of(
                                            this.baseUrl + "/screenshots/chess-screenshot-1.jpg",
                                            this.baseUrl + "/screenshots/chess-screenshot-2.jpg"
                                            )
                                    ),
                            INITIAL_GAME_SPECS.price()
                            ),
                    allAchievements.stream()
                            .map(achievement -> AchievementDto.fromDomain(achievement, this.baseUrl))
                            .toList(),
                    allAiBots.stream()
                            .map(aiBot -> AiBotDto.fromDomain(aiBot, this.baseUrl))
                            .toList(),
                    GAME_RULES,
                    true,
                    true
            );
            registrationClient.registerService(request);
        } catch (Exception e) {
            log.error("Error registering service", e);
            throw e;
        }
    }

    public static GameSpecsDto getInitialGameSpecs() {
        return INITIAL_GAME_SPECS;
    }

    public static String getGameId() {
        return GAME_ID;
    }

}
