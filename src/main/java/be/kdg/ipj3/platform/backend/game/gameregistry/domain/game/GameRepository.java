package be.kdg.ipj3.platform.backend.game.gameregistry.domain.game;

import be.kdg.ipj3.platform.backend.common.domain.EntityRepository;

import java.util.List;

public interface GameRepository extends EntityRepository<Game, GameId> {
    List<Category> findAllDistinctCategories();
    List<Game> findByQuery(GameQuery query);
    List<GameId> findAllGameIds();
}
