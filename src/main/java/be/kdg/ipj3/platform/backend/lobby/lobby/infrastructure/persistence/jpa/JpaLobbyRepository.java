package be.kdg.ipj3.platform.backend.lobby.lobby.infrastructure.persistence.jpa;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.data.domain.Pageable;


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

    Optional<JpaLobbyEntity> findByMatchId(UUID matchId);

    Optional<JpaLobbyEntity> findFirstByHumanPlayers_IdAndGameIdOrderByLastUpdatedAtDesc(
            UUID playerId,
            String gameId
    );


    Optional<JpaLobbyEntity> findByInviteCode(String inviteCode);
}
