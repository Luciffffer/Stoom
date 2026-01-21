package be.kdg.ipj3.tictactoe.backend.infrastructure.config.commandlinerunners;

import be.kdg.ipj3.tictactoe.backend.domain.achievement.Achievement;
import be.kdg.ipj3.tictactoe.backend.domain.achievement.AchievementRepository;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.boot.CommandLineRunner;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import com.fasterxml.jackson.core.type.TypeReference;

import java.io.InputStream;
import java.util.List;

@Component
@Order(1)
public class AchievementLoader implements CommandLineRunner {

    private final AchievementRepository achievementRepository;
    private final ObjectMapper objectMapper;

    public AchievementLoader(AchievementRepository achievementRepository, ObjectMapper objectMapper) {
        this.achievementRepository = achievementRepository;
        this.objectMapper = objectMapper;
    }

    @Override
    public void run(String... args) throws Exception {

        InputStream inputStream = getClass().getResourceAsStream("/achievements.json");

        List<Achievement> list = objectMapper.readValue(
                inputStream,
                new TypeReference<List<Achievement>>() {}
        );

        for (Achievement incoming : list) {
            achievementRepository.findById(incoming.getId())
                    .ifPresentOrElse(existing -> {
                        // Create updated copy (replace old entity)
                        Achievement updated = new Achievement(
                                existing.getId(),
                                incoming.getName(),
                                incoming.getDescription(),
                                incoming.getIconUrl()
                        );

                        achievementRepository.save(updated);
                    }, () -> {
                        // Insert new achievement
                        achievementRepository.save(incoming);
                    });
        }
    }


}
