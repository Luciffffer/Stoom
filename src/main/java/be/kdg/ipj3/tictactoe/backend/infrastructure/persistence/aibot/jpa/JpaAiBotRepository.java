package be.kdg.ipj3.tictactoe.backend.infrastructure.persistence.aibot.jpa;

import org.springframework.data.jpa.repository.JpaRepository;

public interface JpaAiBotRepository extends JpaRepository<JpaAiBotEntity, String> {
}
