package be.kdg.ipj3.platform.backend.lobby.lobby.application;

import be.kdg.ipj3.platform.backend.common.domain.exception.NotFoundException;
import be.kdg.ipj3.platform.backend.common.infrastructure.files.PublicFileManager;
import be.kdg.ipj3.platform.backend.lobby.lobby.domain.lobby.playerprojection.PlayerProjection;
import be.kdg.ipj3.platform.backend.lobby.lobby.domain.lobby.playerprojection.PlayerProjectionId;
import be.kdg.ipj3.platform.backend.lobby.lobby.domain.lobby.playerprojection.PlayerProjectionRepository;
import be.kdg.ipj3.platform.backend.user.internalapi.UserCreatedEvent;
import be.kdg.ipj3.platform.backend.user.internalapi.UserUpdatedEvent;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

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

        final PlayerProjectionId playerProjectionId = new PlayerProjectionId(event.getUserId());

        if (playerProjectionRepository.findById(playerProjectionId).isPresent()) {
            throw new IllegalStateException("PlayerProjection already exists for user ID: " + event.getUserId());
        }

        final String avatarUrl = publicFileManager.getPublicUrl(event.getAvatarUrl());

        PlayerProjection playerProjection = new PlayerProjection(playerProjectionId, event.getUsername(), avatarUrl);

        playerProjectionRepository.save(playerProjection);
        log.info("Created PlayerProjection for user ID {}", event.getUserId());
    }

    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void HandleUserUpdatedEvent(UserUpdatedEvent event) {
        log.debug("Handling UserUpdatedEvent for user ID {}", event.getUserId());
        PlayerProjectionId playerProjectionId = new PlayerProjectionId(event.getUserId());
        PlayerProjection playerProjection = playerProjectionRepository.findById(playerProjectionId)
                .orElseThrow(() -> new NotFoundException("PlayerProjection not found for ID: " + event.getUserId()));

        String avatarUrl = publicFileManager.getPublicUrl(event.getAvatarUrl());

        playerProjection.updateData(event.getUsername(), avatarUrl);
        playerProjectionRepository.save(playerProjection);
        log.info("Updated PlayerProjection for user ID {}", event.getUserId());
    }
}