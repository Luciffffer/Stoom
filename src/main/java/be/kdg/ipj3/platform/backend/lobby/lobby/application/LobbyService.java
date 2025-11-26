package be.kdg.ipj3.platform.backend.lobby.lobby.application;

import be.kdg.ipj3.platform.backend.lobby.lobby.domain.GameId;
import be.kdg.ipj3.platform.backend.lobby.lobby.domain.Lobby;
import be.kdg.ipj3.platform.backend.lobby.lobby.domain.LobbyType;
import be.kdg.ipj3.platform.backend.lobby.lobby.domain.PlayerId;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class LobbyService {
    private static final Logger log = LoggerFactory.getLogger(LobbyService.class);

    public Lobby createLobby(GameId gameId, LobbyType type, PlayerId hostPlayerId) {
        log.debug("Creating lobby for gameId: {}, type: {}, hostPlayerId: {}", gameId, type, hostPlayerId);

        Lobby lobby = Lobby.create(gameId, type, 2, hostPlayerId);
        log.info("Lobby created with ID: {}", lobby.getId());

        return lobby;
    }
}