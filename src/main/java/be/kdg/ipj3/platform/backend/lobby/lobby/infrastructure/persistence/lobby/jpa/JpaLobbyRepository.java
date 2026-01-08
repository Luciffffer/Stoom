package be.kdg.ipj3.platform.backend.lobby.lobby.infrastructure.persistence.lobby.jpa;

import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;


import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface JpaLobbyRepository extends JpaRepository<JpaLobbyEntity, UUID> {

    @Query("""
    SELECT l
    FROM JpaLobbyEntity l
    WHERE :playerId IN (SELECT hp.id FROM l.humanPlayers hp)
      AND l.lobbyStatus NOT IN ('ENDED', 'ERROR')
""")    Optional<JpaLobbyEntity> findByHumanPlayerId(@Param("playerId") UUID playerId);

    @Query("SELECT l FROM JpaLobbyEntity l JOIN l.humanPlayers hp " +
            "WHERE hp.id = :playerId AND l.gameId = :gameId " +
            "AND l.lobbyStatus != 'ENDED' AND l.lobbyStatus != 'ERROR'")
    Optional<JpaLobbyEntity> findActiveLobbyByHumanPlayersIdAndGameId(
            @Param("playerId") UUID playerId,
            @Param("gameId") String gameId
    );

    @Query("SELECT l FROM JpaLobbyEntity l WHERE l.lobbyType = 'PUBLIC' AND l.lobbyStatus = 'PREGAME'")
    List<JpaLobbyEntity> findAllPublicLobbiesInPreGameStatus();

    @Query("SELECT l FROM JpaLobbyEntity l JOIN l.humanPlayers hp " +
            "WHERE hp.id = :playerId AND l.gameId = :gameId " +
            "AND l.lobbyStatus = 'ENDED' " +
            "ORDER BY l.lastUpdatedAt DESC ")
    List<JpaLobbyEntity> findEndedLobbiesByPlayerIdAndGameId(
          @Param("playerId") UUID playerId,
          @Param("gameId") String gameId,
          Pageable pageable
    );

    @Query("SELECT l FROM JpaLobbyEntity l JOIN l.humanPlayers hp " +
            "WHERE hp.id = :playerId AND l.id = :lobbyId")
    Optional<JpaLobbyEntity> findByIdAndPlayerId(UUID lobbyId, UUID playerId);

    Optional<JpaLobbyEntity> findByMatchId(UUID matchId);

    Optional<JpaLobbyEntity> findFirstByHumanPlayers_IdAndGameIdOrderByLastUpdatedAtDesc(
            UUID playerId,
            String gameId
    );


    Optional<JpaLobbyEntity> findByInviteCode(String inviteCode);
}
