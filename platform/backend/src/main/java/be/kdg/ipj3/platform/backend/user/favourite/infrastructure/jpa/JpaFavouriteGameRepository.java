package be.kdg.ipj3.platform.backend.user.favourite.infrastructure.jpa;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface JpaFavouriteGameRepository extends JpaRepository<JpaFavouriteGameEntity, UUID> {
    List<JpaFavouriteGameEntity> findAllByUserId(UUID userId);
    Optional<JpaFavouriteGameEntity> findByGameIdAndUserId(String gameId, UUID userId);
}
