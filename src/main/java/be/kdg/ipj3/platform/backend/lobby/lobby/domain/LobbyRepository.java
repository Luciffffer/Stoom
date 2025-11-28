package be.kdg.ipj3.platform.backend.lobby.lobby.domain;

import be.kdg.ipj3.platform.backend.common.domain.EntityRepository;

import java.util.Optional;

public interface LobbyRepository extends EntityRepository<Lobby, LobbyId> {

    Optional<Lobby> findLobbyByPlayerId(PlayerId playerId);
}