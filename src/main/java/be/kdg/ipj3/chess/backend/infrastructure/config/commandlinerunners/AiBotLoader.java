package be.kdg.ipj3.chess.backend.infrastructure.config.commandlinerunners;

import be.kdg.ipj3.chess.backend.domain.aibot.AiBot;
import be.kdg.ipj3.chess.backend.domain.aibot.AiBotId;
import be.kdg.ipj3.chess.backend.domain.aibot.AiBotRepository;
import be.kdg.ipj3.chess.backend.infrastructure.config.commandlinerunners.inputs.AiBotInput;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.boot.CommandLineRunner;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

import java.io.InputStream;
import java.util.List;

@Component
@Order(2)
public class AiBotLoader implements CommandLineRunner {

    private final AiBotRepository aiBots;
    private final ObjectMapper objectMapper;

    public AiBotLoader(AiBotRepository aiBots, ObjectMapper objectMapper) {
        this.aiBots = aiBots;
        this.objectMapper = objectMapper;
    }

    @Override
    public void run(String... args) throws Exception {

        InputStream inputStream = getClass().getResourceAsStream("/aiBots.json");

        List<AiBotInput> list = objectMapper.readValue(
                inputStream,
                new TypeReference<List<AiBotInput>>() {}
        );

        for (AiBotInput incoming : list) {
            aiBots.findById(new AiBotId(incoming.id()))
                    .ifPresentOrElse(aiBot -> {
                        // Update existing AiBot if needed
                        var newAiBot = new AiBot(
                                aiBot.id(),
                                incoming.difficultyLevel(),
                                incoming.iconPath(),
                                incoming.order()
                        );

                        aiBots.save(newAiBot);
                    }, () -> {
                        var aiBot = new AiBot(
                                new AiBotId(incoming.id()),
                                incoming.difficultyLevel(),
                                incoming.iconPath(),
                                incoming.order()
                        );

                        aiBots.save(aiBot);
                    });
        }

    }

}
