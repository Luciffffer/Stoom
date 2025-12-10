package be.kdg.ipj3.tictactoe.backend.domain.aibot;

import java.util.List;
import java.util.Optional;

public interface AiBotRepository {
    List<AiBot> findAll();

    Optional<AiBot> findById(String id);

    void save(AiBot aiBot);

    void saveAll(List<AiBot> aiBots);
}
