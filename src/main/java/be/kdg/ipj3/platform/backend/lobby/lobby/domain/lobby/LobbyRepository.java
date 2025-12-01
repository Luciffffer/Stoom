package be.kdg.ipj3.platform.backend.lobby.lobby.domain.lobby;

import be.kdg.ipj3.platform.backend.common.domain.EntityRepository;
import be.kdg.ipj3.platform.backend.lobby.lobby.domain.lobby.player.PlayerId;

import java.util.List;
import java.util.Optional;

public interface LobbyRepository extends EntityRepository<Lobby, LobbyId> {

    Optional<Lobby> findLobbyByPlayerId(PlayerId playerId);

    List<Lobby> findAllPublicLobbiesInPreGameStatus();

    Optional<Lobby> findLobbyByInviteCode(String inviteCode);
}