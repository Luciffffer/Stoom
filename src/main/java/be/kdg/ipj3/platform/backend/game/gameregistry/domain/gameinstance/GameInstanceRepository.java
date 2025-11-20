package be.kdg.ipj3.platform.backend.game.gameregistry.domain.gameinstance;

import be.kdg.ipj3.platform.backend.common.domain.EntityRepository;
import be.kdg.ipj3.platform.backend.game.gameregistry.domain.game.GameId;

import java.util.List;

public interface GameInstanceRepository extends EntityRepository<GameInstance, GameInstanceId> {
    public List<GameInstance> findByGameId(GameId gameId);
}
