package be.kdg.ipj3.platform.backend.lobby.lobby.infrastructure.persistence.jpa;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface JpaLobbyRepository extends JpaRepository<JpaLobbyEntity, UUID> {
    Optional<JpaLobbyEntity> findByPlayersIsContaining(UUID playerId);
}
