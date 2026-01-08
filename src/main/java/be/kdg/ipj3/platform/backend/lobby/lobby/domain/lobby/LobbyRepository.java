package be.kdg.ipj3.platform.backend.lobby.lobby.domain.lobby;

import be.kdg.ipj3.platform.backend.common.domain.EntityRepository;
import be.kdg.ipj3.platform.backend.game.api.GameId;
import be.kdg.ipj3.platform.backend.lobby.lobby.domain.lobby.player.PlayerId;
import be.kdg.ipj3.platform.backend.common.domain.match.MatchId;

import java.util.List;
import java.util.Optional;

public interface LobbyRepository extends EntityRepository<Lobby, LobbyId> {

    Optional<Lobby> findLobbyByPlayerId(PlayerId playerId);

    Optional<Lobby> findLobbyByIdAndPlayerId(LobbyId lobbyId, PlayerId playerId);

    Optional<Lobby> findLastByPlayerIdAndGameId(PlayerId playerId, GameId gameId);

    Optional<Lobby> findByMatchId(MatchId matchId);

    Optional<Lobby> findActiveLobbyByHumanPlayersIdAndGameId(
            PlayerId playerId,
            GameId gameId
    );

    List<Lobby> findAllPublicLobbiesInPreGameStatus();

    List<Lobby> findEndedLobbiesByPlayerIdAndGameId(PlayerId playerId, GameId gameId, int limit, int offset);

    Optional<Lobby> findLobbyByInviteCode(String inviteCode);

    void saveAll(Iterable<Lobby> lobbies);

    void deleteAll(Iterable<Lobby> lobbies);

    void deleteAll();
}