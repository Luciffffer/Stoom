package be.kdg.ipj3.tictactoe.backend.infrastructure.persistence.match.jpa;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface JpaMatchRepository extends JpaRepository<JpaMatchEntity, UUID> {
}
