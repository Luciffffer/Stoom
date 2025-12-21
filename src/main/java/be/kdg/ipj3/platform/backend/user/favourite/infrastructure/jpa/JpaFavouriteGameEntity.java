package be.kdg.ipj3.platform.backend.user.favourite.infrastructure.jpa;

import be.kdg.ipj3.platform.backend.game.internalapi.GameId;
import be.kdg.ipj3.platform.backend.user.favourite.domain.FavouriteGame;
import be.kdg.ipj3.platform.backend.user.favourite.domain.FavouriteGameId;
import be.kdg.ipj3.platform.backend.user.internalapi.UserId;
import jakarta.persistence.*;

import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "favourite_games")
public class JpaFavouriteGameEntity {
    @Id
    private UUID id;

    @Column(nullable = false)
    private String gameId;

    @Column(nullable = false)
    private UUID userId;

    @Column(nullable = false)
    private LocalDateTime markedAt;

    protected JpaFavouriteGameEntity() {} // Required by JPA

    public JpaFavouriteGameEntity(UUID id, String gameId, UUID userId, LocalDateTime markedAt) {
        this.id = id;
        this.userId = userId;
        this.gameId = gameId;
        this.markedAt = markedAt;
    }

    public static JpaFavouriteGameEntity fromDomain(FavouriteGame favouriteGame) {
        return new JpaFavouriteGameEntity(
              favouriteGame.getId().id(),
                favouriteGame.getGameId().value(),
                favouriteGame.getUserId().id(),
                favouriteGame.getMarkedAt()
        );
    }

    public FavouriteGame toDomain() {
        return new FavouriteGame(
                new FavouriteGameId(id),
                new GameId(gameId),
                new UserId(userId),
                markedAt
        );
    }
}