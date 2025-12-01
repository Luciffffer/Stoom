package be.kdg.ipj3.platform.backend.lobby.lobby.infrastructure.persistence.jpa;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface JpaLobbyRepository extends JpaRepository<JpaLobbyEntity, UUID> {

    @Query("SELECT l FROM JpaLobbyEntity l JOIN l.humanPlayers hp WHERE hp.id = :playerId")
    Optional<JpaLobbyEntity> findByHumanPlayerId(@Param("playerId") UUID playerId);

    @Query("SELECT l FROM JpaLobbyEntity l WHERE l.lobbyType = 'PUBLIC' AND l.lobbyStatus = 'PREGAME'")
    List<JpaLobbyEntity> findAllPublicLobbiesInPreGameStatus();

    Optional<JpaLobbyEntity> findByInviteCode(String inviteCode);
}
