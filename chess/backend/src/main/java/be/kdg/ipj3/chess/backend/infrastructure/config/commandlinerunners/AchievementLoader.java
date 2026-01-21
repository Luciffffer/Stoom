package be.kdg.ipj3.chess.backend.infrastructure.config.commandlinerunners;

import be.kdg.ipj3.chess.backend.domain.achievement.Achievement;
import be.kdg.ipj3.chess.backend.domain.achievement.AchievementId;
import be.kdg.ipj3.chess.backend.domain.achievement.AchievementRepository;
import be.kdg.ipj3.chess.backend.infrastructure.config.commandlinerunners.inputs.AchievementInput;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.boot.CommandLineRunner;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

import java.io.InputStream;
import java.util.List;

@Component
@Order(1)
public class AchievementLoader implements CommandLineRunner {

    private final AchievementRepository achievements;
    private final ObjectMapper objectMapper;

    public AchievementLoader(
            AchievementRepository achievements,
            ObjectMapper objectMapper
    ) {
        this.achievements = achievements;
        this.objectMapper = objectMapper;
    }

    @Override
    public void run(String... args) throws Exception {

        InputStream inputStream = getClass().getResourceAsStream("/achievements.json");

        List<AchievementInput> list = objectMapper.readValue(
                inputStream,
                new TypeReference<List<AchievementInput>>() {}
        );

        for (AchievementInput incoming : list) {
            achievements.findById(new AchievementId(incoming.id()))
                    .ifPresentOrElse(existing -> {
                        // Create updated copy (replace old entity)
                        Achievement updated = new Achievement(
                                existing.getId(),
                                incoming.name(),
                                incoming.description(),
                                incoming.iconPath()
                        );

                        achievements.save(updated);
                    }, () -> {
                        // Insert new achievement
                        achievements.save(new Achievement(
                                new AchievementId(incoming.id()),
                                incoming.name(),
                                incoming.description(),
                                incoming.iconPath()
                        ));
                    });
        }
    }


}
