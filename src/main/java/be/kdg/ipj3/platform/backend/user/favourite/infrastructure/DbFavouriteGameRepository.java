package be.kdg.ipj3.platform.backend.user.favourite.infrastructure;

import be.kdg.ipj3.platform.backend.game.internalapi.GameId;
import be.kdg.ipj3.platform.backend.user.favourite.domain.FavouriteGame;
import be.kdg.ipj3.platform.backend.user.favourite.domain.FavouriteGameId;
import be.kdg.ipj3.platform.backend.user.favourite.domain.FavouriteGameRepository;
import be.kdg.ipj3.platform.backend.user.favourite.infrastructure.jpa.JpaFavouriteGameEntity;
import be.kdg.ipj3.platform.backend.user.favourite.infrastructure.jpa.JpaFavouriteGameRepository;
import be.kdg.ipj3.platform.backend.user.internalapi.UserId;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public class DbFavouriteGameRepository implements FavouriteGameRepository {

    private final JpaFavouriteGameRepository jpaFavouriteGameRepository;

    public DbFavouriteGameRepository(JpaFavouriteGameRepository jpaFavouriteGameRepository) {
        this.jpaFavouriteGameRepository = jpaFavouriteGameRepository;
    }

    @Override
    public void save(FavouriteGame favouriteGame) {
        JpaFavouriteGameEntity jpaFavouriteGameEntity = JpaFavouriteGameEntity.fromDomain(favouriteGame);
        this.jpaFavouriteGameRepository.save(jpaFavouriteGameEntity);
    }


    @Override
    public Optional<FavouriteGame> findById(FavouriteGameId favouriteGameId) {
        return jpaFavouriteGameRepository.findById(favouriteGameId.id())
                .map(JpaFavouriteGameEntity::toDomain);
    }


    @Override
    public List<FavouriteGame> findAllByUserId(UserId userId) {
        return jpaFavouriteGameRepository.findAllByUserId(userId.id())
                .stream()
                .map(JpaFavouriteGameEntity::toDomain)
                .toList();
    }

    @Override
    public void delete(FavouriteGame favouriteGame) {
        jpaFavouriteGameRepository.delete(JpaFavouriteGameEntity.fromDomain(favouriteGame));
    }

    @Override
    public Optional<FavouriteGame> findByGameIdAndUserId(GameId gameId, UserId userId) {
        return jpaFavouriteGameRepository.findByGameIdAndUserId(gameId.value(), userId.id())
                .map(JpaFavouriteGameEntity::toDomain);
    }
}
