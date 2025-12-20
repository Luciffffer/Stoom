package be.kdg.ipj3.platform.backend.lobby.lobby.infrastructure.persistence.playerprojection.jpa;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface JpaPlayerProjectionRepository extends JpaRepository<JpaPlayerProjectionEntity, UUID> {
}
