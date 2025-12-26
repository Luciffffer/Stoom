package be.kdg.ipj3.anticorruptionlayer.infrastructure.adapter;

import be.kdg.ipj3.anticorruptionlayer.infrastructure.client.platform.dto.AchievementDto;
import be.kdg.ipj3.anticorruptionlayer.infrastructure.client.platform.dto.AiBotDto;
import be.kdg.ipj3.anticorruptionlayer.infrastructure.client.platform.dto.GameSpecsDto;
import be.kdg.ipj3.anticorruptionlayer.infrastructure.client.platform.dto.RegistrationRequest;
import be.kdg.ipj3.anticorruptionlayer.infrastructure.messaging.messages.GameRegisteredMessage;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

@Component
public class GameMessageToPlatformRequestMapper {

    @Value("${service.platform.registration.version}")
    private int version;

    @Value("${service.platform.registration.baseUrl}")
    private String baseUrl;

    @Value("${service.platform.registration.healthCheckUrl}")
    private String healthCheckUrl;

    private static final GameSpecsDto DEFAULT_GAME_SPECS = new GameSpecsDto(
            "Kdg Chess",
            "Immerse yourself in a sleek and intuitive online chess experience where players of all skill levels can challenge opponents " +
                    "from around the world, sharpen their strategy against adaptive AI, and explore a variety of game modes—from rapid matches to deep, " +
                    "contemplative classics—all within a clean interface that makes every move seamless, engaging, and endlessly replayable.",
            "Karel de Grote Hogeschool",
            new ArrayList<>(List.of("1v1", "Strategy", "Competitive", "Fast-Paced")),
            2,
            null,
            null,
            null,
            BigDecimal.valueOf(124.99)
    );

    public RegistrationRequest toRegistrationRequest(GameRegisteredMessage message) {
        return new RegistrationRequest(
                "blitz-chess",
                baseUrl,
                healthCheckUrl,
                message.frontendUrl(),
                version,
                enrichGameSpecs(),
                mapAchievements(message.availableAchievements()),
                new ArrayList<AiBotDto>(),
                "Standard chess rules apply."
        );
    }

    private GameSpecsDto enrichGameSpecs() {
        return new GameSpecsDto(
                DEFAULT_GAME_SPECS.title(),
                DEFAULT_GAME_SPECS.description(),
                DEFAULT_GAME_SPECS.publisher(),
                DEFAULT_GAME_SPECS.categories(),
                DEFAULT_GAME_SPECS.playerCount(),
                baseUrl + "/header.jpg",
                baseUrl + "/header.jpg",
                new ArrayList<>(List.of(
                        baseUrl + "/header.jpg",
                        baseUrl + "/header.jpg"
                )),
                DEFAULT_GAME_SPECS.price()
        );
    }

    private List<AchievementDto> mapAchievements(List<GameRegisteredMessage.Achievement> achievements) {
        return achievements.stream()
                .map(a -> new AchievementDto(
                        a.code(),
                        a.code(),
                        a.description(),
                        "https://cdn-icons-png.flaticon.com/512/1378/1378582.png"
                ))
                .toList();
    }
}
