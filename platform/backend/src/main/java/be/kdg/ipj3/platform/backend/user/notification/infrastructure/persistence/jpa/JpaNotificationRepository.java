package be.kdg.ipj3.platform.backend.user.notification.infrastructure.persistence.jpa;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface JpaNotificationRepository extends JpaRepository<JpaNotificationEntity, UUID> {

    List<JpaNotificationEntity> findByUserIdOrderByCreatedAtDesc(UUID userId);

    List<JpaNotificationEntity> findByUserId(UUID userId);

    long countByUserIdAndReadFalse(UUID userId);
}
