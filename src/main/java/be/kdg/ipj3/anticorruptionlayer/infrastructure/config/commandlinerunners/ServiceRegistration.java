package be.kdg.ipj3.anticorruptionlayer.infrastructure.config.commandlinerunners;


import be.kdg.ipj3.anticorruptionlayer.infrastructure.client.gameserver.GameServerClient;
import be.kdg.ipj3.anticorruptionlayer.infrastructure.client.gameserver.dto.ExternalRegistrationRequest;
import be.kdg.ipj3.anticorruptionlayer.infrastructure.client.gameserver.dto.ExternalRegistrationRequestResponse;
import be.kdg.ipj3.anticorruptionlayer.infrastructure.client.platform.PlatformClient;
import be.kdg.ipj3.anticorruptionlayer.infrastructure.client.platform.dto.GameSpecsDto;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Component
//@Order(3) // run after achievements and ai bots are loaded
public class ServiceRegistration implements CommandLineRunner {

    private final Logger log = LoggerFactory.getLogger(ServiceRegistration.class);

    private final PlatformClient platformClient;

    private final GameServerClient gameServerClient;

    private static final String GAME_ID = "blitz-chess";

    @Value("${service.platform.registration.version}")
    private String version;

    @Value("${service.platform.registration.baseUrl}")
    private String baseUrl;

    @Value("${service.platform.registration.healthCheckUrl}")
    private String healthCheckUrl;

    @Value("${service.platform.registration.required}")
    private boolean registrationRequired;

    private static final GameSpecsDto INITIAL_GAME_SPECS = new GameSpecsDto(
            "Blitz Chess",
            "Immerse yourself in a sleek and intuitive online chess experience where players of all skill levels can challenge opponents " +
                    "from around the world, sharpen their strategy against adaptive AI, and explore a variety of game modes—from rapid matches to deep, " +
                    "contemplative classics—all within a clean interface that makes every move seamless, engaging, and endlessly replayable.",
            "Stoom",
            new ArrayList<>(
                    List.of("1v1", "Strategy", "Competitive", "Fast-Paced")
            ),
            2,
            null,
            null,
            null,
            BigDecimal.valueOf(124.99)
    );

    public ServiceRegistration(
            final PlatformClient platformClient, GameServerClient gameServerClient
    ) {
        this.platformClient = platformClient;
        this.gameServerClient = gameServerClient;
    }

    @Override
    public void run(String... args) throws Exception {
        if (!registrationRequired) {
            log.info("Service registration is disabled.");
            return;
        }
        registerToGameServer();
    }

    public void registerToGameServer() {

        // Register service
        ExternalRegistrationRequestResponse test = gameServerClient.registerService(UUID.randomUUID(), new ExternalRegistrationRequest("placeholder"));

        if (!test.status().equals("success")) {
            log.error("Error registering service to game server");
            throw new RuntimeException("Error registering service to game server");
        }

        // Fetch achievements
//        var allAchievements = achievements.findAll();

//        System.out.println("achievements to register:");
//        for (var a : allAchievements) {
//            System.out.println(" - " + a.toString());
//        }

        // Fetch AI bots
//        var allAiBots = aiBots.findAll();

//        ArrayList<AchievementDto> fakeAchievements = new ArrayList<>();
//        fakeAchievements.add(new AchievementDto("achv1", "First Win", "Win your first game", "https://images.chesscomfiles.com/uploads/v1/images_users/tiny_mce/Nevisaurus_Rex/phpcJxj0v.png"));
//        var fakeAiBots = new ArrayList<AiBotDto>();
//
//        var fakeFrontendMountUrl = "https://frontend.example.com/games/blitz-chess/play";
//
//        try {
//            log.info("Starting registration service...");
//            var request = new RegistrationRequest(
//                    GAME_ID,
//                    baseUrl,
//                    healthCheckUrl,
//                    fakeFrontendMountUrl,
//                    Integer.parseInt(version),
//                    new GameSpecsDto(
//                            INITIAL_GAME_SPECS.title(),
//                            INITIAL_GAME_SPECS.description(),
//                            INITIAL_GAME_SPECS.publisher(),
//                            INITIAL_GAME_SPECS.categories(),
//                            INITIAL_GAME_SPECS.playerCount(),
//                            "https://www.europechess.org/wp-content/uploads/2024/11/32-scaled.jpg",
//                            "https://www.europechess.org/wp-content/uploads/2024/11/32-scaled.jpg",
//                            new ArrayList<>(
//                                    List.of(
//                                            "https://mgchessfoundation.nz/wp-content/uploads/2023/12/gm-samy-shoker-cm-felix-xie-700x441.jpg"
//                                    )
//                            ),
//                            INITIAL_GAME_SPECS.price()
//                    ),
//                    fakeAchievements,
//                    fakeAiBots,
//                    "Standard chess rules apply. The game is played on a square board of eight rows (called ranks) and eight columns (called files). The player with the white pieces moves first."
//            );
//            platformClient.registerService(request);
//        } catch (Exception e) {
//            log.error("Error registering service", e);
//            throw e;
//        }
    }

    public static GameSpecsDto getInitialGameSpecs() {
        return INITIAL_GAME_SPECS;
    }

    public static String getGameId() {
        return GAME_ID;
    }

}
