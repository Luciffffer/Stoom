package be.kdg.ipj3.tictactoe.backend.application;

import be.kdg.ipj3.tictactoe.backend.domain.aibot.AiBot;
import be.kdg.ipj3.tictactoe.backend.domain.aibot.AiBotRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
@Transactional(readOnly = true)
public class AiBotService {

    private final AiBotRepository aiBotRepository;

    public AiBotService(AiBotRepository aiBotRepository) {
        this.aiBotRepository = aiBotRepository;
    }

    public List<AiBot> getAllAiBots() {
        return aiBotRepository.findAll();
    }

    public Optional<AiBot> getAiBotById(String id) {
        return aiBotRepository.findById(id);
    }

    // Validates if the given AI bot ID is supported.
    public boolean isSupported(String aiBotId) {
        if (aiBotId == null) return false;
        return aiBotRepository.findById(aiBotId).isPresent();
    }
}
