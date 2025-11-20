package be.kdg.ipj3.platform.backend.game.gameregistry.infrastructure.persistence.game.jpa;

import org.springframework.data.jpa.repository.JpaRepository;

public interface JpaGameRepository extends JpaRepository<JpaGameEntity, String> {
}
