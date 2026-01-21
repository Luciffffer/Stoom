package be.kdg.ipj3.tictactoe.backend.infrastructure.persistence.aibot;

import be.kdg.ipj3.tictactoe.backend.domain.aibot.AiBot;
import be.kdg.ipj3.tictactoe.backend.domain.aibot.AiBotRepository;
import be.kdg.ipj3.tictactoe.backend.infrastructure.persistence.aibot.jpa.JpaAiBotEntity;
import be.kdg.ipj3.tictactoe.backend.infrastructure.persistence.aibot.jpa.JpaAiBotRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public class DbAiBotRepository implements AiBotRepository {

    private final JpaAiBotRepository jpaAiBotRepository;

    public DbAiBotRepository(JpaAiBotRepository jpaAiBotRepository) {
        this.jpaAiBotRepository = jpaAiBotRepository;
    }

    @Override
    public List<AiBot> findAll() {
        return this.jpaAiBotRepository.findAll().stream()
                .map(JpaAiBotEntity::toDomain)
                .toList();
    }

    @Override
    public Optional<AiBot> findById(String id) {
        return this.jpaAiBotRepository.findById(id)
                .map(JpaAiBotEntity::toDomain);
    }

    @Override
    public void save(AiBot aiBot) {
        JpaAiBotEntity entity = JpaAiBotEntity.fromDomain(aiBot);
        this.jpaAiBotRepository.save(entity);
    }

    @Override
    public void saveAll(List<AiBot> aiBots) {
        List<JpaAiBotEntity> entities = aiBots.stream()
                .map(JpaAiBotEntity::fromDomain)
                .toList();
        this.jpaAiBotRepository.saveAll(entities);
    }
}
