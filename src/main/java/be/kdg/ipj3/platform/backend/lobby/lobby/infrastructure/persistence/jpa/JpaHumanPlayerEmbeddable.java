package be.kdg.ipj3.platform.backend.lobby.lobby.infrastructure.persistence.jpa;

import be.kdg.ipj3.platform.backend.lobby.lobby.domain.lobby.player.HumanPlayer;
import be.kdg.ipj3.platform.backend.lobby.lobby.domain.lobby.player.PlayerId;
import be.kdg.ipj3.platform.backend.lobby.lobby.domain.session.SessionId;
import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;

import java.util.UUID;

@Embeddable
public class JpaHumanPlayerEmbeddable {

    @Column(name = "user_id", nullable = false)
    private UUID id;

    @Column(name = "session_id", nullable = true)
    private UUID sessionId;

    public JpaHumanPlayerEmbeddable() { } // For JPA

    public JpaHumanPlayerEmbeddable(UUID id, UUID sessionId) {
        this.id = id;
        this.sessionId = sessionId;
    }

    // Mapping methods

    public static JpaHumanPlayerEmbeddable fromDomain(HumanPlayer humanPlayer) {
        var sessionIdValue = humanPlayer.getSessionId() != null
                ? humanPlayer.getSessionId().value()
                : null;

        return new JpaHumanPlayerEmbeddable(
                humanPlayer.getPlayerId().id(),
                sessionIdValue
        );
    }

    public HumanPlayer toDomain() {
        return new HumanPlayer(
                new PlayerId(this.id),
                this.sessionId != null ? new SessionId(this.sessionId) : null
        );
    }

}
