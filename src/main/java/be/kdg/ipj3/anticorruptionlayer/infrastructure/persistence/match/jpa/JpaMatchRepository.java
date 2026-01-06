package be.kdg.ipj3.anticorruptionlayer.infrastructure.persistence.match.jpa;

import be.kdg.ipj3.anticorruptionlayer.domain.match.MatchStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface JpaMatchRepository extends JpaRepository<JpaMatchEntity, UUID> {

    @Query("SELECT m FROM JpaMatchEntity m JOIN m.players p WHERE p = :playerId AND m.status = 'IN_PROGRESS'")
    Optional<JpaMatchEntity> findActiveMatchByUserId(UUID playerId);

    List<JpaMatchEntity> findByStatus(MatchStatus status);
}
