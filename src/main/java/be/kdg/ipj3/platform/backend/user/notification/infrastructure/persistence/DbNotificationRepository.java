package be.kdg.ipj3.platform.backend.user.notification.infrastructure.persistence;

import be.kdg.ipj3.platform.backend.user.internalapi.UserId;
import be.kdg.ipj3.platform.backend.user.notification.domain.Notification;
import be.kdg.ipj3.platform.backend.user.notification.domain.NotificationId;
import be.kdg.ipj3.platform.backend.user.notification.domain.NotificationRepository;
import be.kdg.ipj3.platform.backend.user.notification.infrastructure.persistence.jpa.JpaNotificationEntity;
import be.kdg.ipj3.platform.backend.user.notification.infrastructure.persistence.jpa.JpaNotificationRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public class DbNotificationRepository implements NotificationRepository {

    private final JpaNotificationRepository jpaNotificationRepository;

    public DbNotificationRepository(JpaNotificationRepository jpaNotificationRepository) {
        this.jpaNotificationRepository = jpaNotificationRepository;
    }

    @Override
    public void save(Notification notification) {
        JpaNotificationEntity entity = JpaNotificationEntity.fromDomain(notification);
        jpaNotificationRepository.save(entity);
    }

    @Override
    public Optional<Notification> findById(NotificationId id) {
        return jpaNotificationRepository.findById(id.id())
                .map(JpaNotificationEntity::toDomain);
    }

    @Override
    public List<Notification> findByUserId(UserId userId) {
        return jpaNotificationRepository.findByUserId(userId.id())
                .stream()
                .map(JpaNotificationEntity::toDomain)
                .toList();
    }

    @Override
    public List<Notification> findByUserIdOrderByCreatedAtDesc(UserId userId) {
        return jpaNotificationRepository.findByUserIdOrderByCreatedAtDesc(userId.id())
                .stream()
                .map(JpaNotificationEntity::toDomain)
                .toList();
    }

    @Override
    public long countUnreadByUserId(UserId userId) {
        return jpaNotificationRepository.countByUserIdAndReadFalse(userId.id());
    }
}
