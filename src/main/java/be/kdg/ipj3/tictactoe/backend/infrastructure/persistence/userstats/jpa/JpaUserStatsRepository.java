package be.kdg.ipj3.tictactoe.backend.infrastructure.persistence.userstats.jpa;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface JpaUserStatsRepository extends JpaRepository<JpaUserStatsEntity, UUID> {
}
