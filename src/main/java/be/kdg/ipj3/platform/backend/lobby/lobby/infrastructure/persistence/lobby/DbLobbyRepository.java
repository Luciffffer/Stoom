package be.kdg.ipj3.platform.backend.lobby.lobby.infrastructure.persistence.lobby;

import be.kdg.ipj3.platform.backend.game.api.GameId;
import be.kdg.ipj3.platform.backend.lobby.lobby.domain.lobby.Lobby;
import be.kdg.ipj3.platform.backend.lobby.lobby.domain.lobby.LobbyId;
import be.kdg.ipj3.platform.backend.lobby.lobby.domain.lobby.LobbyRepository;
import be.kdg.ipj3.platform.backend.lobby.lobby.domain.lobby.player.PlayerId;
import be.kdg.ipj3.platform.backend.common.domain.match.MatchId;
import be.kdg.ipj3.platform.backend.lobby.lobby.infrastructure.persistence.lobby.jpa.JpaLobbyEntity;
import be.kdg.ipj3.platform.backend.lobby.lobby.infrastructure.persistence.lobby.jpa.JpaLobbyRepository;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.StreamSupport;

@Repository
public class DbLobbyRepository implements LobbyRepository {
    private final JpaLobbyRepository jpaLobbyRepository;

    public DbLobbyRepository(JpaLobbyRepository jpaLobbyRepository) {
        this.jpaLobbyRepository = jpaLobbyRepository;
    }

    @Override
    public void saveAll(Iterable<Lobby> lobbies) {
        List<JpaLobbyEntity> entities = StreamSupport.stream(lobbies.spliterator(), false)
                .map(JpaLobbyEntity::fromDomain)
                .toList();
        jpaLobbyRepository.saveAll(entities);
    }

    @Override
    public void deleteAll(Iterable<Lobby> lobbies) {
        List<UUID> ids = StreamSupport.stream(lobbies.spliterator(), false)
                .map(l -> l.getId().id())
                .toList();
        jpaLobbyRepository.deleteAllById(ids);
    }

    @Override
    public Optional<Lobby> findById(LobbyId lobbyId) {
        return jpaLobbyRepository.findById(lobbyId.id())
                .map(JpaLobbyEntity::toDomain);
    }

    @Override
    public Optional<Lobby> findActiveLobbyByHumanPlayersIdAndGameId(
            PlayerId playerId,
            GameId gameId
    ) {
        return jpaLobbyRepository.findActiveLobbyByHumanPlayersIdAndGameId(
                        playerId.id(),
                        gameId.value()
                )
                .map(JpaLobbyEntity::toDomain);
    }

    @Override
    public List<Lobby> findAll() {
        return jpaLobbyRepository.findAll()
                .stream()
                .map(JpaLobbyEntity::toDomain)
                .toList();
    }

    @Override
    public List<Lobby> findAllPublicLobbiesInPreGameStatus() {
        return jpaLobbyRepository.findAllPublicLobbiesInPreGameStatus()
                .stream()
                .map(JpaLobbyEntity::toDomain)
                .toList();
    }

    @Override
    public List<Lobby> findEndedLobbiesByPlayerIdAndGameId(PlayerId playerId, GameId gameId, int limit, int offset) {
        int pageNumber = limit == 0 ? 0 : (offset / limit);
        int pageSize = Math.max(limit, 10);

        return jpaLobbyRepository.findEndedLobbiesByPlayerIdAndGameId(
                        playerId.id(),
                        gameId.value(),
                        PageRequest.of(pageNumber, pageSize)
                )
                .stream()
                .map(JpaLobbyEntity::toDomain)
                .toList();
    }

    @Override
    public Optional<Lobby> findLobbyByIdAndPlayerId(LobbyId lobbyId, PlayerId playerId) {
        return jpaLobbyRepository.findByIdAndPlayerId(lobbyId.id(), playerId.id())
                .map(JpaLobbyEntity::toDomain);
    }

    @Override
    public Optional<Lobby> findLobbyByInviteCode(String inviteCode) {
        return jpaLobbyRepository.findByInviteCode(inviteCode)
                .map(JpaLobbyEntity::toDomain);
    }

    @Override
    public void deleteAll() {
        jpaLobbyRepository.deleteAll();
    }

    @Override
    public Optional<Lobby> findByMatchId(MatchId matchId) {
        return jpaLobbyRepository.findByMatchId(matchId.value())
                .map(JpaLobbyEntity::toDomain);
    }

    @Override
    public long count() {
        return jpaLobbyRepository.count();
    }

    @Override
    public void save(Lobby lobby) {
        jpaLobbyRepository.save(JpaLobbyEntity.fromDomain(lobby));
    }

    @Override
    public void delete(Lobby lobby) {
        jpaLobbyRepository.deleteById(lobby.getId().id());
    }

    @Override
    public Optional<Lobby> findLobbyByPlayerId(PlayerId playerId) {
        return jpaLobbyRepository.findByHumanPlayerId(playerId.id())
                .map(JpaLobbyEntity::toDomain);
    }

    @Override
    public Optional<Lobby> findLastByPlayerIdAndGameId(PlayerId playerId, GameId gameId) {
        return jpaLobbyRepository.findFirstByHumanPlayers_IdAndGameIdOrderByLastUpdatedAtDesc(playerId.id(), gameId.value())
                .map(JpaLobbyEntity::toDomain);
    }
}
