package be.kdg.ipj3.tictactoe.backend.infrastructure.config.commandlinerunners;

import be.kdg.ipj3.tictactoe.backend.domain.aibot.AiBot;
import be.kdg.ipj3.tictactoe.backend.domain.aibot.AiBotRepository;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

import java.io.InputStream;
import java.util.List;

@Component
@Order(1) // Run before ServiceRegistration
public class AiBotLoader implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(AiBotLoader.class);
    private final AiBotRepository aiBotRepository;
    private final ObjectMapper objectMapper;

    public AiBotLoader(AiBotRepository aiBotRepository, ObjectMapper objectMapper) {
        this.aiBotRepository = aiBotRepository;
        this.objectMapper = objectMapper;
    }

    @Override
    public void run(String... args) throws Exception {
        log.info("Loading AI bots from aibots.json...");

        InputStream inputStream = getClass().getResourceAsStream("/aibots.json");

        if (inputStream == null) {
            log.warn("aibots.json not found, skipping AI bot loading");
            return;
        }

        List<AiBot> bots = objectMapper.readValue(
                inputStream,
                new TypeReference<List<AiBot>>() {}
        );

        for (AiBot incoming : bots) {
            aiBotRepository.findById(incoming.getId())
                    .ifPresentOrElse(existing -> {
                        // Update existing bot
                        AiBot updated = new AiBot(
                                existing.getId(),
                                incoming.getDifficultyLevel(),
                                incoming.getIconUrl(),
                                incoming.getDisplayOrder());
                        aiBotRepository.save(updated);
                        log.debug("Updated AI bot: {}", updated.getId());
                    }, () -> {
                        // Insert new bot
                        aiBotRepository.save(incoming);
                        log.debug("Inserted AI bot: {}", incoming.getId());
                    });
        }

        log.info("Loaded {} AI bots", bots.size());
    }
}
