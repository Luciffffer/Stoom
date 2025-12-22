package be.kdg.ipj3.platform.backend.lobby.lobby.infrastructure.persistence.lobby.jpa;

import be.kdg.ipj3.platform.backend.lobby.lobby.domain.lobby.player.AiPlayer;
import be.kdg.ipj3.platform.backend.lobby.lobby.domain.lobby.player.PlayerId;
import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;

import java.util.UUID;

@Embeddable
public class JpaAiPlayerEmbeddable {
    @Column(name = "ai_player_id", nullable = false)
    private UUID id;

    @Column(name = "ai_type_id", nullable = false)
    private String aiTypeId;

    protected JpaAiPlayerEmbeddable() { } // For JPA

    public JpaAiPlayerEmbeddable(
            UUID id,
            String aiTypeId
    ) {
        this.id = id;
        this.aiTypeId = aiTypeId;
    }

    // Mapping methods

    public static JpaAiPlayerEmbeddable fromDomain(AiPlayer aiPlayer) {
        return new JpaAiPlayerEmbeddable(
                aiPlayer.playerId().id(),
                aiPlayer.aiTypeId()
        );
    }

    public AiPlayer toDomain() {
        return new AiPlayer(new PlayerId(id), aiTypeId);
    }

}
