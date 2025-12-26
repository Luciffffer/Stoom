package be.kdg.ipj3.anticorruptionlayer.infrastructure.adapter;

import be.kdg.ipj3.anticorruptionlayer.domain.game.Achievement;
import be.kdg.ipj3.anticorruptionlayer.domain.game.Game;
import be.kdg.ipj3.anticorruptionlayer.domain.game.GameSpecs;
import be.kdg.ipj3.anticorruptionlayer.infrastructure.messaging.messages.GameRegisteredMessage;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.List;

@Component
public class GameMessageToDomainMapper {

    @Value("${service.platform.registration.version}")
    private int version;

    @Value("${service.platform.registration.baseUrl}")
    private String baseUrl;

    @Value("${service.platform.registration.healthCheckUrl}")
    private String healthCheckUrl;

    public Game toDomain(GameRegisteredMessage message) {
        List<Achievement> achievements = message.availableAchievements().stream()
                .map(a -> new Achievement(
                        a.code(),
                        formatName(a.code()),
                        a.description(),
                        "https://cdn-icons-png.flaticon.com/512/1378/1378582.png"
                ))
                .toList();

        GameSpecs specs = new GameSpecs(
                "Kdg Chess",
                "Immerse yourself in a sleek and intuitive online chess experience where players of all skill levels can challenge opponents from around the world.",
                "Karel de Grote Hogeschool",
                List.of("1v1", "Strategy", "Competitive", "Fast-Paced"),
                2,
                baseUrl + "/header.jpg",
                baseUrl + "/header.jpg",
                List.of(baseUrl + "/header.jpg", baseUrl + "/header.jpg"),
                BigDecimal.valueOf(124.99)
        );

        return Game.create(
                "blitz-chess",
                baseUrl,
                healthCheckUrl,
                message.frontendUrl(),
                version,
                specs,
                achievements,
                "Standard chess rules apply."
        );
    }

    private String formatName(String code) {
        if (code == null || code.isBlank()) return code;
        String replaced = code.replace("_", " ").toLowerCase();
        return replaced.substring(0, 1).toUpperCase() + replaced.substring(1);
    }
}