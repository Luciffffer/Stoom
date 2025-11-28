package be.kdg.ipj3.platform.backend.lobby.lobby.infrastructure.persistence.jpa;

import be.kdg.ipj3.platform.backend.lobby.lobby.domain.*;
import jakarta.persistence.*;

import java.util.List;
import java.util.UUID;

@Entity
@Table(name = "lobbies")
public class JpaLobbyEntity {
    @Id
    private UUID id;
    @Column(nullable = false)
    private String gameId;
    @Column(nullable = false)
    @Enumerated(EnumType.STRING)
    private LobbyType lobbyType;
    @Column(nullable = false)
    private int maxPlayers;
    @Column(nullable = false)
    private UUID hostPlayerId;
    @ElementCollection
    @CollectionTable(name = "lobby_players", joinColumns = @JoinColumn(name = "lobby_id"))
    @Column(name = "player_id", nullable = false)
    private List<UUID> players;
    @Column
    private String inviteCode;
    @Column(nullable = false)
    @Enumerated(EnumType.STRING)
    private LobbyStatus lobbyStatus;


    protected JpaLobbyEntity() {
    } // For JPA

    public JpaLobbyEntity(UUID id, String gameId, LobbyType lobbyType, int maxPlayers, UUID hostPlayerId, List<UUID> players, String inviteCode, LobbyStatus lobbyStatus) {
        this.id = id;
        this.gameId = gameId;
        this.lobbyType = lobbyType;
        this.maxPlayers = maxPlayers;
        this.hostPlayerId = hostPlayerId;
        this.players = players;
        this.inviteCode = inviteCode;
        this.lobbyStatus = lobbyStatus;
    }

    public static JpaLobbyEntity fromDomain(Lobby lobby) {
        return new JpaLobbyEntity(lobby.getId().id(), lobby.getGameId().id(), lobby.getType(), lobby.getMaxPlayers(), lobby.getHostPlayerId().id(), lobby.getPlayers().stream().map(PlayerId::id).toList(), lobby.getInviteCode(), lobby.getStatus());
    }

    public Lobby toDomain() {
        return new Lobby(new LobbyId(id), new GameId(gameId), lobbyType, maxPlayers, new PlayerId(hostPlayerId), players.stream().map(PlayerId::new).toList(), inviteCode, lobbyStatus);
    }
}


