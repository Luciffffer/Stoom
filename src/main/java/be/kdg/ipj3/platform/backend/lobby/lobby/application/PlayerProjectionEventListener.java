package be.kdg.ipj3.platform.backend.lobby.lobby.application;

import be.kdg.ipj3.platform.backend.common.infrastructure.files.PublicFileManager;
import be.kdg.ipj3.platform.backend.lobby.lobby.domain.lobby.playerprojection.PlayerProjection;
import be.kdg.ipj3.platform.backend.lobby.lobby.domain.lobby.playerprojection.PlayerProjectionId;
import be.kdg.ipj3.platform.backend.lobby.lobby.domain.lobby.playerprojection.PlayerProjectionRepository;
import be.kdg.ipj3.platform.backend.user.internalapi.events.UserCreatedEvent;
import be.kdg.ipj3.platform.backend.user.internalapi.events.UserUpdatedEvent;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

import java.util.UUID;

@Service
@Transactional
public class PlayerProjectionEventListener {

    private static final Logger log = LogManager.getLogger(PlayerProjectionEventListener.class);
    private final PlayerProjectionRepository playerProjectionRepository;
    private final PublicFileManager publicFileManager;


    public PlayerProjectionEventListener(PlayerProjectionRepository playerProjectionRepository, PublicFileManager publicFileManager) {
        this.playerProjectionRepository = playerProjectionRepository;
        this.publicFileManager = publicFileManager;
    }

    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void handleUserCreatedEvent(UserCreatedEvent event) {
        log.debug("Handling UserCreatedEvent for user ID {}", event.getUserId());
        upsertPlayerProjection(event.getUserId(), event.getUsername(), event.getAvatarUrl());
        log.info("Created PlayerProjection for user ID {}", event.getUserId());
    }

    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void handleUserUpdatedEvent(UserUpdatedEvent event) {
        log.debug("Handling UserUpdatedEvent for user ID {}", event.getUserId());
        upsertPlayerProjection(event.getUserId(), event.getUsername(), event.getAvatarUrl());
        log.info("Updated PlayerProjection for user ID {}", event.getUserId());
    }

    private void upsertPlayerProjection(UUID userId, String username, String avatarUrlPath) {
        PlayerProjectionId playerProjectionId = new PlayerProjectionId(userId);
        String avatarUrl = publicFileManager.getPublicUrl(avatarUrlPath);

        // Because we are working with projections, we can simply overwrite the existing projection.
        // If the data is identical, hibernate will skip the update.

        PlayerProjection playerProjection = new PlayerProjection(playerProjectionId, username, avatarUrl);
        playerProjectionRepository.save(playerProjection);
    }
}