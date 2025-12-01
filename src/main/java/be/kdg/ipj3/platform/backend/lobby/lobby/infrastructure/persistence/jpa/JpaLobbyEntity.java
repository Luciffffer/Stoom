package be.kdg.ipj3.platform.backend.lobby.lobby.infrastructure.persistence.jpa;

import be.kdg.ipj3.platform.backend.lobby.lobby.domain.game.GameId;
import be.kdg.ipj3.platform.backend.lobby.lobby.domain.lobby.Lobby;
import be.kdg.ipj3.platform.backend.lobby.lobby.domain.lobby.LobbyId;
import be.kdg.ipj3.platform.backend.lobby.lobby.domain.lobby.LobbyStatus;
import be.kdg.ipj3.platform.backend.lobby.lobby.domain.lobby.LobbyType;
import be.kdg.ipj3.platform.backend.lobby.lobby.domain.lobby.player.PlayerId;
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

    @ElementCollection(fetch = FetchType.EAGER)
    @CollectionTable(
            name = "lobby_human_players",
            joinColumns = @JoinColumn(name = "lobby_id")
    )
    private List<JpaHumanPlayerEmbeddable> humanPlayers;

    @ElementCollection(fetch = FetchType.EAGER)
    @CollectionTable(
            name = "lobby_ai_players",
            joinColumns = @JoinColumn(name = "lobby_id")
    )
    private List<JpaAiPlayerEmbeddable> aiPlayers;

    @Column
    private String inviteCode;
    @Column(nullable = false)
    @Enumerated(EnumType.STRING)
    private LobbyStatus lobbyStatus;

    @Column(nullable = true)
    private UUID hostPlayerId;


    protected JpaLobbyEntity() {
    } // For JPA

    public JpaLobbyEntity(
            UUID id,
            String gameId,
            LobbyType lobbyType,
            int maxPlayers,
            List<JpaHumanPlayerEmbeddable> humanPlayers,
            List<JpaAiPlayerEmbeddable> aiPlayers,
            String inviteCode,
            LobbyStatus lobbyStatus,
            UUID hostPlayerId
    ) {
        this.id = id;
        this.gameId = gameId;
        this.lobbyType = lobbyType;
        this.maxPlayers = maxPlayers;
        this.humanPlayers = humanPlayers;
        this.aiPlayers = aiPlayers;
        this.inviteCode = inviteCode;
        this.lobbyStatus = lobbyStatus;
        this.hostPlayerId = hostPlayerId;
    }

    public static JpaLobbyEntity fromDomain(Lobby lobby) {
        return new JpaLobbyEntity(
                lobby.getId().id(),
                lobby.getGameId().id(),
                lobby.getType(),
                lobby.getMaxPlayers(),
                lobby.getHumanPlayers().stream()
                        .map(JpaHumanPlayerEmbeddable::fromDomain)
                        .toList(),
                lobby.getAiPlayers().stream()
                        .map(JpaAiPlayerEmbeddable::fromDomain)
                        .toList(),
                lobby.getInviteCode(),
                lobby.getStatus(),
                lobby.getHost().id()
        );
    }

    public Lobby toDomain() {
        return new Lobby(
                new LobbyId(id),
                new GameId(gameId),
                lobbyType,
                maxPlayers,
                humanPlayers.stream()
                        .map(JpaHumanPlayerEmbeddable::toDomain)
                        .toList(),
                aiPlayers.stream()
                        .map(JpaAiPlayerEmbeddable::toDomain)
                        .toList(),
                inviteCode,
                lobbyStatus,
                new PlayerId(hostPlayerId)
        );
    }
}


