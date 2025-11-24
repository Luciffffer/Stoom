package be.kdg.ipj3.platform.backend.game.gameregistry.infrastructure.persistence.game;

import be.kdg.ipj3.platform.backend.game.gameregistry.domain.game.Game;
import be.kdg.ipj3.platform.backend.game.gameregistry.domain.game.GameId;
import be.kdg.ipj3.platform.backend.game.gameregistry.domain.game.GameRepository;
import be.kdg.ipj3.platform.backend.game.gameregistry.infrastructure.persistence.game.jpa.JpaGameEntity;
import be.kdg.ipj3.platform.backend.game.gameregistry.infrastructure.persistence.game.jpa.JpaGameRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public class DbGameRepository implements GameRepository {

    private final JpaGameRepository jpaGameRepository;
    private static final Logger log = LoggerFactory.getLogger(DbGameRepository.class);

    public DbGameRepository(JpaGameRepository jpaGameRepository) {
        this.jpaGameRepository = jpaGameRepository;
    }

    // SELECT

    @Override
    public Optional<Game> findById(GameId id) {
        log.debug("Finding game by id: {}", id);
        try {
            return jpaGameRepository.findById(id.value())
                    .map(JpaGameEntity::toDomain);
        } catch (Exception e) {
            log.error("Error finding game by id: {}", id, e);
            throw e;
        }
    }

    @Override
    public List<Game> findAll() {
        log.debug("Finding all games");
        try {
            return jpaGameRepository.findAll()
                    .stream()
                    .map(JpaGameEntity::toDomain)
                    .toList();
        } catch (Exception e) {
            log.error("Error finding all games", e);
            throw e;
        }
    }

    @Override
    public long count() {
        log.debug("Counting all games");
        try {
            return jpaGameRepository.count();
        } catch (Exception e) {
            log.error("Error counting all games", e);
            throw e;
        }
    }

    // INSERT / UPDATE

    @Override
    public void save(Game entity) {
        log.debug("Saving game: {}", entity);
        try {
            JpaGameEntity jpaGameEntity = JpaGameEntity.fromDomain(entity);
            jpaGameRepository.save(jpaGameEntity);
            log.debug("Game saved successfully: {}", entity);
        } catch (Exception e) {
            log.error("Error saving game: {}", entity, e);
            throw e;
        }
    }

    // DELETE

    @Override
    public void delete(Game entity) {
        log.debug("Deleting game: {}", entity);
        try {
            JpaGameEntity jpaGameEntity = JpaGameEntity.fromDomain(entity);
            jpaGameRepository.delete(jpaGameEntity);
            log.debug("Game deleted successfully: {}", entity);
        } catch (Exception e) {
            log.error("Error deleting game: {}", entity, e);
            throw e;
        }
    }

}
