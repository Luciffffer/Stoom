package be.kdg.ipj3.tictactoe.backend.infrastructure.config.commandlinerunners;

import be.kdg.ipj3.tictactoe.backend.application.AchievementService;
import be.kdg.ipj3.tictactoe.backend.application.AiBotService;
import be.kdg.ipj3.tictactoe.backend.infrastructure.client.RegistrationClient;
import be.kdg.ipj3.tictactoe.backend.infrastructure.client.dto.AchievementDto;
import be.kdg.ipj3.tictactoe.backend.infrastructure.client.dto.AiBotDto;
import be.kdg.ipj3.tictactoe.backend.infrastructure.client.dto.GameSpecsDto;
import be.kdg.ipj3.tictactoe.backend.infrastructure.client.dto.RegistrationRequest;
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
@Order(2) // run after achievements and AI bots are loaded
public class ServiceRegistration implements CommandLineRunner {

    private final RegistrationClient registrationClient;
    private final AchievementService achievementService;
    private final AiBotService aiBotService;
    private final Logger log = LoggerFactory.getLogger(ServiceRegistration.class);

    private static final String GAME_ID = "tictactoe";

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
            "Tic Tac Teen",
            "This classic two-player strategy game challenges opponents to outsmart each other on a simple 3×3 grid. " +
                    "Players take turns placing their symbols in empty spaces, racing to be the first to align three in a row—horizontally, " +
                    "vertically, or diagonally. Easy to learn yet endlessly replayable, it’s a perfect quick-thinking showdown for all ages, " +
                    "ideal for travel, family game nights, or sharpening strategic skills in just a few minutes.",
            "Stoom",
            new ArrayList<>(
                    List.of("1v1", "Strategy", "Casual", "Easy")
            ),
            2,
            null,
            null,
            null,
            BigDecimal.valueOf(3.99)
    );

    public ServiceRegistration(RegistrationClient registrationClient,
                               AchievementService achievementService,
                               AiBotService aiBotService) {
        this.registrationClient = registrationClient;
        this.achievementService = achievementService;
        this.aiBotService = aiBotService;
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

        // Fetch achievements & map
        var achievements = achievementService.getAllAchievements()
                .stream()
                .map(a -> new AchievementDto(
                        a.getId(),
                        a.getName(),
                        a.getDescription(),
                        baseUrl + "/" + a.getIconUrl()
                ))
                .toList();

        // Fetch AI bots & map
        var aiBots = aiBotService.getAllAiBots()
                .stream()
                .map(bot -> new AiBotDto(
                        bot.getId(),
                        bot.getDifficultyLevel(),
                        baseUrl + "/" + bot.getIconUrl(),
                        bot.getDisplayOrder()
                ))
                .toList();

        log.info("Registering with {} achievements and {} AI bots", achievements.size(), aiBots.size());

        try {
            log.info("Starting registration service...");
            var request = new RegistrationRequest(
                    GAME_ID,
                    baseUrl,
                    healthCheckUrl,
                    Integer.parseInt(version),
                    new GameSpecsDto(
                            INITIAL_GAME_SPECS.title(),
                            INITIAL_GAME_SPECS.description(),
                            INITIAL_GAME_SPECS.publisher(),
                            INITIAL_GAME_SPECS.categories(),
                            INITIAL_GAME_SPECS.playerCount(),
                            this.baseUrl + "/tictactoe_banner_16-9.jpg",
                            this.baseUrl + "/tictactoe_banner_16-5.jpg",
                            new ArrayList<>(
                                    List.of(
                                            this.baseUrl + "/tictactoe_screenshot_1.png",
                                            this.baseUrl + "/tictactoe_screenshot_2.png"
                                    )
                            ),
                            INITIAL_GAME_SPECS.price()
                    ),
                    achievements,
                    aiBots,
                    frontendMountUrl,
                    "Tic-Tac-Toe is a two-player game played on a 3×3 grid. Players take turns placing their symbol (X or O) in an empty cell. The goal is to be the first to form a line of three symbols horizontally, vertically, or diagonally. If all cells are filled and no player has three in a row, the game ends in a draw. Invalid moves, such as placing a symbol in an occupied cell, are not allowed."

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
