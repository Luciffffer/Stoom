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
        Specification<JpaGameEntity> spec = buildQuerySpecification(query);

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
    public List<Game> findByQueryAndIds(GameQuery query, List<GameId> gameIds) {
        log.debug("Finding games by query and ids: {}, ids count: {}", query, gameIds.size());

        if (gameIds.isEmpty()) {
            log.debug("No game IDs provided, returning empty list");
            return List.of();
        }

        try {
            Specification<JpaGameEntity> spec = buildQuerySpecification(query);

            // Add ID filter
            List<String> ids = gameIds.stream()
                    .map(GameId::value)
                    .toList();
            spec = spec.and((root, cq, cb) -> root.get("id").in(ids));

            return jpaGameRepository.findAll(spec)
                    .stream()
                    .map(JpaGameEntity::toDomain)
                    .toList();
        } catch (Exception e) {
            log.error("Error finding games by query and ids: {}", query, e);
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




    // Helpers

    private Specification<JpaGameEntity> buildQuerySpecification(GameQuery query) {
        Specification<JpaGameEntity> spec = Specification.unrestricted();

        spec = spec.and(buildSearchSpecification(query));
        spec = spec.and(buildCategorySpecification(query));
        spec = spec.and(buildFavouriteSpecification(query));
        spec = spec.and(buildSortSpecification(query));

        return spec;
    }

    private Specification<JpaGameEntity> buildSearchSpecification(GameQuery query) {
        if (query.searchTerm().isEmpty()) {
            return Specification.unrestricted();
        }

        String search = "%" + query.searchTerm().get().toLowerCase() + "%";
        return (root, cq, cb) -> cb.or(
                cb.like(cb.lower(root.get("information").get("title")), search),
                cb.like(cb.lower(root.get("information").get("description")), search),
                cb.like(cb.lower(root.get("information").get("publisher")), search)
        );
    }

    private Specification<JpaGameEntity> buildCategorySpecification(GameQuery query) {
        if (query.categories().isEmpty()) {
            return Specification.unrestricted();
        }

        var categoryNames = query.categories()
                .stream()
                .map(Category::name)
                .toList();

        return (root, cq, cb) -> {
            var join = root.join("information").join("categories");
            return join.in(categoryNames);
        };
    }

    private Specification<JpaGameEntity> buildFavouriteSpecification(GameQuery query) {
        if (!query.favouriteCategory()) {
            return Specification.unrestricted();
        }

        Set<String> favouriteGameIds = query.favouriteGameIds();
        return (root, cq, cb) -> {
            if (favouriteGameIds.isEmpty()) {
                return cb.disjunction(); // No matches if no favourites
            }
            return root.get("id").in(favouriteGameIds);
        };
    }

    private Specification<JpaGameEntity> buildSortSpecification(GameQuery query) {
        return (root, cq, cb) -> {
            switch (query.sortOrder()) {
                case TITLE_ASC -> cq.orderBy(cb.asc(root.get("information").get("title")));
                case TITLE_DESC -> cq.orderBy(cb.desc(root.get("information").get("title")));
                case OLDEST -> cq.orderBy(cb.asc(root.get("lastUpdatedAt")));
                case NEWEST -> cq.orderBy(cb.desc(root.get("lastUpdatedAt")));
            }
            return cb.conjunction();
        };
    }



}
