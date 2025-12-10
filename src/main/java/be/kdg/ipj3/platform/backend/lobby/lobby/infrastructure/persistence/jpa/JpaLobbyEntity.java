package be.kdg.ipj3.platform.backend.lobby.lobby.infrastructure.persistence.jpa;

import be.kdg.ipj3.platform.backend.communication.internalapi.ConversationId;
import be.kdg.ipj3.platform.backend.lobby.lobby.domain.game.GameId;
import be.kdg.ipj3.platform.backend.lobby.lobby.domain.lobby.Lobby;
import be.kdg.ipj3.platform.backend.lobby.lobby.domain.lobby.LobbyId;
import be.kdg.ipj3.platform.backend.lobby.lobby.domain.lobby.LobbyStatus;
import be.kdg.ipj3.platform.backend.lobby.lobby.domain.lobby.LobbyType;
import be.kdg.ipj3.platform.backend.lobby.lobby.domain.lobby.player.PlayerId;
import be.kdg.ipj3.platform.backend.lobby.lobby.domain.match.MatchId;
import jakarta.persistence.*;

import java.time.LocalDateTime;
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

    @Column(nullable = true)
    private String errorMessage;

    @Column(nullable = false)
    private int maxPlayers;

    @Column(nullable = true)
    private UUID matchId;

    @Column(nullable = true)
    private UUID conversationId;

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
//
//    @Column(nullable = true)
//    private UUID hostPlayerId;

    @Column(nullable = false)
    private LocalDateTime lastUpdatedAt;

    protected JpaLobbyEntity() {
    } // For JPA

    public JpaLobbyEntity(
            UUID id,
            String gameId,
            LobbyType lobbyType,
            String errorMessage,
            int maxPlayers,
            UUID matchId,
            List<JpaHumanPlayerEmbeddable> humanPlayers,
            List<JpaAiPlayerEmbeddable> aiPlayers,
            String inviteCode,
            LobbyStatus lobbyStatus,
//            UUID hostPlayerId,
            LocalDateTime lastUpdatedAt,
            UUID conversationId
    ) {
        this.id = id;
        this.gameId = gameId;
        this.lobbyType = lobbyType;
        this.errorMessage = errorMessage;
        this.maxPlayers = maxPlayers;
        this.matchId = matchId;
        this.humanPlayers = humanPlayers;
        this.aiPlayers = aiPlayers;
        this.inviteCode = inviteCode;
        this.lobbyStatus = lobbyStatus;
//        this.hostPlayerId = hostPlayerId;
        this.lastUpdatedAt = lastUpdatedAt;
        this.conversationId = conversationId;
    }

    public static JpaLobbyEntity fromDomain(Lobby lobby) {
        var matchId = lobby.getMatchId() != null ? lobby.getMatchId().value() : null;
        var conversationId = lobby.getConversationId() != null ? lobby.getConversationId().id() : null;

        return new JpaLobbyEntity(
                lobby.getId().id(),
                lobby.getGameId().id(),
                lobby.getType(),
                lobby.getErrorMessage(),
                lobby.getMaxPlayers(),
                matchId,
                lobby.getHumanPlayers().stream()
                        .map(JpaHumanPlayerEmbeddable::fromDomain)
                        .toList(),
                lobby.getAiPlayers().stream()
                        .map(JpaAiPlayerEmbeddable::fromDomain)
                        .toList(),
                lobby.getInviteCode(),
                lobby.getStatus(),
//                lobby.getHost().id(),
                lobby.getLastUpdatedAt(),
                conversationId
        );
    }

    public Lobby toDomain() {
        return new Lobby(
                new LobbyId(id),
                new GameId(gameId),
                lobbyType,
                errorMessage,
                maxPlayers,
                new MatchId(matchId),
                humanPlayers.stream()
                        .map(JpaHumanPlayerEmbeddable::toDomain)
                        .toList(),
                aiPlayers.stream()
                        .map(JpaAiPlayerEmbeddable::toDomain)
                        .toList(),
                inviteCode,
                lobbyStatus,
//                new PlayerId(hostPlayerId),
                lastUpdatedAt,
                conversationId != null ? new ConversationId(conversationId) : null
        );
    }
}


