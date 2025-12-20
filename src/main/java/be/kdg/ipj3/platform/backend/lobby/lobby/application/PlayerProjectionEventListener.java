package be.kdg.ipj3.platform.backend.lobby.lobby.application;

import be.kdg.ipj3.platform.backend.common.domain.exception.NotFoundException;
import be.kdg.ipj3.platform.backend.common.infrastructure.websockets.WebSocketMessagePublisher;
import be.kdg.ipj3.platform.backend.common.infrastructure.websockets.WebSocketTopics;
import be.kdg.ipj3.platform.backend.communication.internalapi.ConversationApi;
import be.kdg.ipj3.platform.backend.communication.internalapi.ConversationView;
import be.kdg.ipj3.platform.backend.lobby.lobby.api.dto.LobbyDto;
import be.kdg.ipj3.platform.backend.lobby.lobby.domain.lobby.Lobby;
import be.kdg.ipj3.platform.backend.lobby.lobby.domain.lobby.LobbyRepository;
import be.kdg.ipj3.platform.backend.lobby.lobby.domain.lobby.events.LobbyMergedEvent;
import be.kdg.ipj3.platform.backend.lobby.lobby.domain.lobby.events.LobbyStartedEvent;
import be.kdg.ipj3.platform.backend.lobby.lobby.domain.lobby.events.LobbyUpdatedEvent;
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

import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@Transactional
public class PlayerProjectionEventListener {

    private static final Logger log = LogManager.getLogger(PlayerProjectionEventListener.class);
    private final PlayerProjectionRepository playerProjectionRepository;


    public PlayerProjectionEventListener(PlayerProjectionRepository playerProjectionRepository) {
        this.playerProjectionRepository = playerProjectionRepository;
    }

//    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
//    @Transactional(propagation = Propagation.REQUIRES_NEW)
//    public void handleLobbyMergedEvent(LobbyMergedEvent event) {
//        log.info("Handling LobbyMergedEvent from lobby ID {} to lobby ID {}", event.getFromLobbyId(), event.getTargetLobbyId());
//        Lobby targetLobby = lobbyRepository.findById(event.getTargetLobbyId())
//                .orElseThrow(() -> new NotFoundException("Lobby not found for ID: " + event.getTargetLobbyId().id()));
//
//        webSocketMessagePublisher.publish(WebSocketTopics.lobby(event.getFromLobbyId().id()), LobbyDto.from(targetLobby));
//    }

    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void handleUserCreatedEvent(UserCreatedEvent event) {
        log.info("Handling UserCreatedEvent for user ID {}", event.getUserId());
        PlayerProjectionId playerProjectionId = new PlayerProjectionId(event.getUserId());
        PlayerProjection playerProjection = new PlayerProjection(playerProjectionId, event.getUsername(), event.getAvatarUrl());
        playerProjectionRepository.save(playerProjection);
    }

    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void HandleUserUpdatedEvent(UserUpdatedEvent event) {
        log.info("Handling UserUpdatedEvent for user ID {}", event.getUserId());
        PlayerProjectionId playerProjectionId = new PlayerProjectionId(event.getUserId());
        PlayerProjection playerProjection = playerProjectionRepository.findById(playerProjectionId)
                .orElseThrow(() -> new NotFoundException("PlayerProjection not found for ID: " + event.getUserId()));
        playerProjection.updateData(event.getUsername(), event.getAvatarUrl());
        playerProjectionRepository.save(playerProjection);
    }

}
