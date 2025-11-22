package be.kdg.ipj3.tictactoe.backend.infrastructure.persistence.session.jpa;

import be.kdg.ipj3.tictactoe.backend.infrastructure.persistence.match.jpa.JpaMatchEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface JpaSessionRepository extends JpaRepository<JpaSessionEntity, UUID> {
}
