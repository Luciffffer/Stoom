package be.kdg.ipj3.platform.backend.user.notification.domain;

import be.kdg.ipj3.platform.backend.user.internalapi.UserId;

import java.util.List;
import java.util.Optional;


public interface NotificationRepository {

    void save(Notification notification);

    Optional<Notification> findById(NotificationId id);

    List<Notification> findByUserId(UserId userId);

    List<Notification> findByUserIdOrderByCreatedAtDesc(UserId userId);

    long countUnreadByUserId(UserId userId);
}
