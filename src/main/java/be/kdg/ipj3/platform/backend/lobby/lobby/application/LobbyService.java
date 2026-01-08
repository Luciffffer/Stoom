package be.kdg.ipj3.platform.backend.lobby.lobby.application;

import be.kdg.ipj3.platform.backend.common.domain.DomainEventPublisher;
import be.kdg.ipj3.platform.backend.common.domain.exception.NotFoundException;
import be.kdg.ipj3.platform.backend.game.api.GameApi;
import be.kdg.ipj3.platform.backend.game.api.GameId;
import be.kdg.ipj3.platform.backend.lobby.lobby.domain.lobby.LobbyId;
import be.kdg.ipj3.platform.backend.user.api.FriendApi;
import be.kdg.ipj3.platform.backend.user.api.UserApi;
import be.kdg.ipj3.platform.backend.user.api.UserId;
import be.kdg.ipj3.platform.backend.lobby.lobby.domain.lobby.Lobby;
import be.kdg.ipj3.platform.backend.lobby.lobby.domain.lobby.LobbyRepository;
import be.kdg.ipj3.platform.backend.lobby.lobby.domain.lobby.LobbyType;
import be.kdg.ipj3.platform.backend.lobby.lobby.domain.lobby.player.PlayerId;
import be.kdg.ipj3.platform.backend.lobby.lobby.domain.lobby.playerprojection.PlayerProjection;
import be.kdg.ipj3.platform.backend.lobby.lobby.domain.lobby.playerprojection.PlayerProjectionId;
import be.kdg.ipj3.platform.backend.lobby.lobby.domain.lobby.playerprojection.PlayerProjectionRepository;
import be.kdg.ipj3.platform.backend.user.api.dtos.UserDto;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
@Transactional
public class LobbyService {
    private static final Logger log = LoggerFactory.getLogger(LobbyService.class);
    private final LobbyRepository lobbyRepository;
    private final PlayerProjectionRepository playerProjectionRepository;
    private final DomainEventPublisher domainEventPublisher;
    private final GameApi gameApi;
    private final FriendApi friendApi;
    private final UserApi userApi;

    public LobbyService(LobbyRepository lobbyRepository, PlayerProjectionRepository playerProjectionRepository, DomainEventPublisher domainEventPublisher, GameApi gameApi, FriendApi friendApi, UserApi userApi) {
        this.lobbyRepository = lobbyRepository;
        this.playerProjectionRepository = playerProjectionRepository;
        this.domainEventPublisher = domainEventPublisher;
        this.gameApi = gameApi;
        this.friendApi = friendApi;
        this.userApi = userApi;
    }

    public LobbyWithPlayerProjectionData createLobby(GameId gameId, LobbyType type, PlayerId hostPlayerId) {
        log.debug("Creating lobby for gameId: {}, type: {}, hostPlayerId: {}", gameId, type, hostPlayerId);

        var game = gameApi.getGameById(gameId);
        if (game == null) {
            throw new NotFoundException("Game not found");
        }

        var existingLobby = lobbyRepository.findActiveLobbyByHumanPlayersIdAndGameId(hostPlayerId, gameId);
        if (existingLobby.isPresent()) {
            log.warn("Player {} is already in a lobby: {}", hostPlayerId, existingLobby.get().getId());
            throw new IllegalStateException("Player is already in a lobby");
        }

        Lobby lobby = Lobby.create(gameId, type, game.gameSpecs().playerCount(), hostPlayerId, game.multiplayerType());
        lobbyRepository.save(lobby);

        log.info("Lobby created with ID: {}", lobby.getId());

        return new LobbyWithPlayerProjectionData(lobby, fetchProjectionsForLobby(lobby));
    }

    public List<LobbyWithPlayerProjectionData> getEndedLobbiesForPlayerWithProjections(
            PlayerId playerId,
            GameId gameId,
            int limit,
            int offset
    ) {
        List<Lobby> lobbies = lobbyRepository.findEndedLobbiesByPlayerIdAndGameId(playerId, gameId, limit, offset);
        log.info("Found {} ended lobbies for player {}", lobbies.size(), playerId);
        return lobbies.stream()
                .map(lobby -> new LobbyWithPlayerProjectionData(lobby, fetchProjectionsForLobby(lobby)))
                .toList();
    }

    public LobbyWithPlayerProjectionData getLobbyByIdAndPlayerId(
            LobbyId lobbyId,
            PlayerId playerId
    ) {
        var lobby = lobbyRepository.findLobbyByIdAndPlayerId(lobbyId, playerId)
                .orElseThrow(() -> {
                    log.warn("No lobby found with id: {} for playerId: {}", lobbyId, playerId);
                    return new NotFoundException("No lobby found with the provided id for the specified player");
                });
        return new LobbyWithPlayerProjectionData(lobby, fetchProjectionsForLobby(lobby));
    }

    public LobbyWithPlayerProjectionData getLastLobbyByPlayerIdAndGameIdWithProjections(PlayerId playerId, GameId gameId) {
        Lobby lobby = getLastLobbyByPlayerIdAndGameId(playerId, gameId);
        return new LobbyWithPlayerProjectionData(lobby, fetchProjectionsForLobby(lobby));
    }

    private Lobby getLastLobbyByPlayerIdAndGameId(PlayerId playerId, GameId gameId) {
        return lobbyRepository.findLastByPlayerIdAndGameId(playerId, gameId)
                .orElseThrow(() -> {
                    log.warn("No last lobby found for playerId: {}", playerId);
                    return new NotFoundException("Player has no previous lobbies");
                });
    }

    public LobbyWithPlayerProjectionData getActiveLobbyWithPlayerProjections(PlayerId playerId, GameId gameId) {
        Lobby lobby = getActiveLobby(playerId, gameId);
        return new LobbyWithPlayerProjectionData(lobby, fetchProjectionsForLobby(lobby));
    }

    private Lobby getActiveLobby(PlayerId playerId, GameId gameId) {
        return lobbyRepository.findActiveLobbyByHumanPlayersIdAndGameId(playerId, gameId)
                .orElseThrow(() -> {
                    log.warn("No active lobby found for playerId: {}", playerId);
                    return new NotFoundException("Player is not in an active lobby for the specified game");
                });
    }

    public void leaveActiveLobby(PlayerId playerId, GameId gameId) {

        log.debug("Player {} is leaving their active lobby for game {}", playerId, gameId);
        Lobby lobby = getActiveLobby(playerId, gameId);
        lobby.removePlayer(playerId);

        if (lobby.getHumanPlayers().isEmpty()) {
            lobbyRepository.delete(lobby);
            log.info("Lobby {} has been deleted as it has no more players", lobby.getId());
            return;
        }
        save(lobby);
        log.info("Player {} has left the lobby {}", playerId, lobby.getId());
    }

//    public LobbyWithPlayerProjectionData requestStart(PlayerId playerId) {
//        log.debug("Player {} is starting the game in their lobby", playerId);
//        Lobby lobby = getLobbyByPlayerId(playerId);
//        lobby.requestStart(playerId);
//        save(lobby);
//        log.info("Game started in lobby {}", lobby.getId());
//        return new LobbyWithPlayerProjectionData(lobby, fetchProjectionsForLobby(lobby));
//    }

    public LobbyWithPlayerProjectionData addAiPlayer(PlayerId playerId, GameId gameId, String aiTypeId) {
        log.debug("Player {} is adding an AI player with type {} to their lobby", playerId, aiTypeId);

        Lobby lobby = getActiveLobby(playerId, gameId);

        // Validate that the aiTypeId exists in the game's supportedAiBots
        if (!gameApi.isValidAiTypeId(gameId.value(), aiTypeId)) {
            log.warn("Invalid AI type ID '{}' for game '{}'", aiTypeId, gameId);
            throw new IllegalArgumentException(
                    "AI type '" + aiTypeId + "' is not supported by game '" + gameId + "'");
        }

        lobby.addAiPlayer(aiTypeId);

        save(lobby);
        log.info("AI player with type {} added to lobby {}", aiTypeId, lobby.getId());

        return new LobbyWithPlayerProjectionData(lobby, fetchProjectionsForLobby(lobby));
    }

    public LobbyWithPlayerProjectionData addPlayerByInviteCode(String inviteCode, PlayerId playerId) {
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
        save(lobby);
        log.info("Player {} has joined lobby {}", playerId, lobby.getId());
        return new LobbyWithPlayerProjectionData(lobby, fetchProjectionsForLobby(lobby));
    }

    public LobbyWithPlayerProjectionData updatePlayerReadyStatus(PlayerId playerId, GameId gameId, boolean ready) {
        log.debug("Player {} is updating their ready status to {}", playerId, ready);
        Lobby lobby = lobbyRepository.findActiveLobbyByHumanPlayersIdAndGameId(playerId, gameId)
                .orElseThrow(() -> {
                    log.warn("No active lobby found for playerId: {}", playerId);
                    return new NotFoundException("Player is not in an active lobby for the specified game");
                });
        lobby.updatePlayerReadyStatus(playerId, ready);
        save(lobby);
        return new LobbyWithPlayerProjectionData(lobby, fetchProjectionsForLobby(lobby));
    }

    public void sendInvitation(PlayerId hostId, GameId gameId, UserId friendId) {
        log.debug("Player {} is inviting friend {} to lobby for game {}", hostId, friendId, gameId);

        Lobby lobby = getActiveLobby(hostId, gameId);

        // Validate that the user is a friend
        if (!friendApi.areFriends(new UserId(hostId.id()), friendId)) {
            log.warn("User {} is not a friend of host {}", friendId, hostId);
            throw new IllegalArgumentException("You can only invite friends to your lobby");
        }

        // Get inviter's username
        UserDto inviter = userApi.getUserById(hostId.id());

        lobby.inviteFriend(hostId, inviter.username(), friendId.id());
        save(lobby);

        log.info("Invitation sent from {} to {} for lobby {}", hostId, friendId, lobby.getId());
    }

    private void save(Lobby lobby) {
        lobbyRepository.save(lobby);
        domainEventPublisher.publishEvents(lobby);
    }

    private List<PlayerProjection> fetchProjectionsForLobby(Lobby lobby) {
        return lobby.getHumanPlayers().stream()
                .map(player -> new PlayerProjectionId(player.getPlayerId().id()))
                .map(playerProjectionRepository::findById)
                .filter(Optional::isPresent)
                .map(Optional::get)
                .toList();
    }
}