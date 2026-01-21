package be.kdg.ipj3.chess.backend.infrastructure.persistence.match.jpa;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.Optional;
import java.util.UUID;

public interface JpaMatchRepository extends JpaRepository<JpaMatchEntity, UUID> {

    @Query("SELECT m FROM JpaMatchEntity m " +
            "JOIN m.humanPlayers h " +
            "WHERE h.id.userId = :userId AND m.endedAt IS NULL")
    Optional<JpaMatchEntity> findActiveMatchByUserId(UUID userId);

    @Query("SELECT COUNT(m) FROM JpaMatchEntity m " +
            "JOIN m.humanPlayers h " +
            "WHERE h.id.userId = :userId")
    long countByUserId(UUID userId);

}
