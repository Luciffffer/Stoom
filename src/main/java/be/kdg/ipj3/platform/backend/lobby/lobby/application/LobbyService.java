package be.kdg.ipj3.platform.backend.lobby.lobby.application;

import be.kdg.ipj3.platform.backend.common.domain.exception.NotFoundException;
import be.kdg.ipj3.platform.backend.lobby.lobby.domain.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class LobbyService {
    private static final Logger log = LoggerFactory.getLogger(LobbyService.class);
    private final LobbyRepository lobbyRepository;

    public LobbyService(LobbyRepository lobbyRepository) {
        this.lobbyRepository = lobbyRepository;
    }


    public Lobby createLobby(GameId gameId, LobbyType type, PlayerId hostPlayerId) {
        log.debug("Creating lobby for gameId: {}, type: {}, hostPlayerId: {}", gameId, type, hostPlayerId);

        var existingLobby = lobbyRepository.findLobbyByPlayerId(hostPlayerId);
        if (existingLobby.isPresent()) {
            log.warn("Player {} is already in a lobby: {}", hostPlayerId, existingLobby.get().getId());
            throw new IllegalStateException("Player is already in a lobby");
        }

        Lobby lobby = Lobby.create(gameId, type, 2, hostPlayerId);
        lobbyRepository.save(lobby);

        log.info("Lobby created with ID: {}", lobby.getId());
        return lobby;
    }

    public Lobby getLobbyByPlayerId(PlayerId playerId) {
        log.debug("Retrieving lobby for playerId: {}", playerId);
        return lobbyRepository.findLobbyByPlayerId(playerId)
                .orElseThrow(() -> {
                    log.warn("No lobby found for playerId: {}", playerId);
                    return new NotFoundException("Player is not in a lobby");
                });
    }

    public void leaveLobby(PlayerId playerId) {

        log.debug("Player {} is leaving their lobby", playerId);
        Lobby lobby = getLobbyByPlayerId(playerId);
        lobby.removePlayer(playerId);


        if (lobby.getPlayers().isEmpty()) {
            lobbyRepository.delete(lobby);
            log.info("Lobby {} has been deleted as it has no more players", lobby.getId());
            return;
        }

        lobbyRepository.save(lobby);
        log.info("Player {} has left the lobby {}", playerId, lobby.getId());
    }


    public Lobby startGame(PlayerId playerId) {
        log.debug("Player {} is starting the game in their lobby", playerId);
        Lobby lobby = getLobbyByPlayerId(playerId);
        lobby.startGame(playerId);
        lobbyRepository.save(lobby);
        log.info("Game started in lobby {}", lobby.getId());
        return lobby;
    }

    public Lobby joinLobbyByInviteCode(String inviteCode, PlayerId playerId) {
        log.debug("Player {} is attempting to join lobby with invite code {}", playerId, inviteCode);
        Lobby lobby = lobbyRepository.findLobbyByInviteCode(inviteCode)
                .orElseThrow(() -> {
                    log.warn("No lobby found with invite code: {}", inviteCode);
                    return new NotFoundException("No lobby found with the provided invite code");
                });

        if (lobbyRepository.findLobbyByPlayerId(playerId).isPresent()) {
            log.warn("Player {} is already in a lobby", playerId);
            throw new IllegalStateException("Player is already in a lobby");
        }

        lobby.addPlayer(playerId);
        lobbyRepository.save(lobby);
        log.info("Player {} has joined lobby {}", playerId, lobby.getId());
        return lobby;
    }
}