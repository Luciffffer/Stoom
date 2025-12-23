package be.kdg.ipj3.platform.backend.game.gameregistry.infrastructure.persistence.game;

import be.kdg.ipj3.platform.backend.game.gameregistry.domain.game.*;
import be.kdg.ipj3.platform.backend.game.gameregistry.infrastructure.persistence.game.jpa.JpaGameEntity;
import be.kdg.ipj3.platform.backend.game.gameregistry.infrastructure.persistence.game.jpa.JpaGameRepository;
import be.kdg.ipj3.platform.backend.game.internalapi.GameId;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.Set;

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
    public List<Game> findAllByIds(List<GameId> gameIds) {
        log.debug("Finding games by ids: {}", gameIds);
        try {
            List<String> ids = gameIds.stream()
                    .map(GameId::value)
                    .toList();
            return jpaGameRepository.findAllById(ids)
                    .stream()
                    .map(JpaGameEntity::toDomain)
                    .toList();
        } catch (Exception e) {
            log.error("Error finding games by ids: {}", gameIds, e);
            throw e;
        }
    }

    @Override
    public List<Game> findByQuery(GameQuery query) {
        Specification<JpaGameEntity> spec = Specification.unrestricted();

        // Search
        if (query.searchTerm().isPresent()) {
            String search = "%" + query.searchTerm().get().toLowerCase() + "%";
            spec = spec.and((root, cq, cb) -> cb.or(
                    cb.like(cb.lower(root.get("information").get("title")), search),
                    cb.like(cb.lower(root.get("information").get("description")), search),
                    cb.like(cb.lower(root.get("information").get("publisher")), search)
            ));
        }

        // Filter by categories
        if (!query.categories().isEmpty()) {
            var categoryNames = query.categories()
                    .stream()
                    .map(Category::name)
                    .toList();
            spec = spec.and((root, cq, cb) -> {
                var join = root.join("information").join("categories");
                return join.in(categoryNames);
            });
        }


        // Filter by favourite games (only if enabled)
        if (query.favouriteCategory()) {
            Set<String> favouriteGameIds = query.favouriteGameIds();
            spec = spec.and((root, cq, cb) -> {
                if (favouriteGameIds.isEmpty()) {
                    return cb.disjunction();
                }
                return root.get("id").in(favouriteGameIds);
            });
        }


        // Sort
        spec = spec.and((root, cq, cb) -> {
            switch (query.sortOrder()) {
                case TITLE_ASC -> {
                    cq.orderBy(cb.asc(root.get("information").get("title")));
                }
                case TITLE_DESC -> {
                    cq.orderBy(cb.desc(root.get("information").get("title")));
                }
                case OLDEST -> {
                    cq.orderBy(cb.asc(root.get("lastUpdatedAt")));
                }
                case NEWEST -> {
                    cq.orderBy(cb.desc(root.get("lastUpdatedAt")));
                }
            }
            return cb.conjunction();
        });



        log.debug("Finding games by query: {}", query);
        try {
            return jpaGameRepository.findAll(spec)
                    .stream()
                    .map(JpaGameEntity::toDomain)
                    .toList();
        } catch (Exception e) {
            log.error("Error finding games by query: {}", query, e);
            throw e;
        }
    }

    @Override
    public List<Category> findAllDistinctCategories() {
        log.debug("Finding all distinct game categories");
        try {
            return jpaGameRepository.findAllDistinctCategories()
                    .stream()
                    .map(Category::new)
                    .toList();
        } catch (Exception e) {
            log.error("Error finding all distinct game categories", e);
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

    @Override
    public void saveAndFlush(Game entity) {
        log.debug("Saving and flushing game: {}", entity);
        try {
            JpaGameEntity jpaGameEntity = JpaGameEntity.fromDomain(entity);
            jpaGameRepository.saveAndFlush(jpaGameEntity);
            log.debug("Game saved and flushed successfully: {}", entity);
        } catch (Exception e) {
            log.error("Error saving and flushing game: {}", entity, e);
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
