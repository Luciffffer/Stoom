package be.kdg.ipj3.platform.backend.game.gameregistry.domain.game;

import be.kdg.ipj3.platform.backend.common.domain.EntityRepository;
import be.kdg.ipj3.platform.backend.game.internalapi.GameId;

import java.util.List;

public interface GameRepository extends EntityRepository<Game, GameId> {
    List<Category> findAllDistinctCategories();
    List<Game> findByQuery(GameQuery query);
    List<Game> findAllByIds(List<GameId> gameIds);
    List<Game> findByQueryAndIds(GameQuery query, List<GameId> gameIds);
    void saveAndFlush(Game entity);
}
