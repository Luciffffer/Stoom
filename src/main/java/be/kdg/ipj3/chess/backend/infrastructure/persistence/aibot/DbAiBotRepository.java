package be.kdg.ipj3.chess.backend.infrastructure.persistence.aibot;

import be.kdg.ipj3.chess.backend.domain.aibot.AiBot;
import be.kdg.ipj3.chess.backend.domain.aibot.AiBotId;
import be.kdg.ipj3.chess.backend.domain.aibot.AiBotRepository;
import be.kdg.ipj3.chess.backend.infrastructure.persistence.aibot.jpa.JpaAiBotEntity;
import be.kdg.ipj3.chess.backend.infrastructure.persistence.aibot.jpa.JpaAiBotRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public class DbAiBotRepository implements AiBotRepository {

    private static final Logger log = LoggerFactory.getLogger(DbAiBotRepository.class);
    private final JpaAiBotRepository aiBots;

    public DbAiBotRepository(JpaAiBotRepository aiBots) {
        this.aiBots = aiBots;
    }

    @Override
    public Optional<AiBot> findById(AiBotId aiBotId) {
        log.debug("Finding AI bot by id {}", aiBotId.value());
        return aiBots.findById(aiBotId.value())
                .map(JpaAiBotEntity::toDomain);
    }

    @Override
    public List<AiBot> findAll() {
        log.debug("Finding all AI bot entities");
        return aiBots.findAll().stream()
                .map(JpaAiBotEntity::toDomain)
                .toList();
    }

    @Override
    public long count() {
        return aiBots.count();
    }

    @Override
    public void save(AiBot entity) {
        log.debug("Saving AI bot with id {}", entity.id().value());
        aiBots.save(JpaAiBotEntity.fromDomain(entity));
    }

    @Override
    public void delete(AiBot entity) {
        log.debug("Deleting AI bot with id {}", entity.id().value());
        aiBots.delete(JpaAiBotEntity.fromDomain(entity));
    }
}
