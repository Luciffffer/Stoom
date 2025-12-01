package be.kdg.ipj3.platform.backend.lobby.lobby.infrastructure.persistence.jpa;

import be.kdg.ipj3.platform.backend.lobby.lobby.domain.lobby.player.AiPlayer;
import be.kdg.ipj3.platform.backend.lobby.lobby.domain.lobby.player.PlayerId;
import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;

import java.util.UUID;

@Embeddable
public class JpaAiPlayerEmbeddable {
    @Column(name = "ai_player_id", nullable = false)
    private UUID id;

    @Column(name = "difficulty", nullable = false)
    @Enumerated(EnumType.STRING)
    private AiPlayer.AiDifficulty difficulty;

    protected JpaAiPlayerEmbeddable() { } // For JPA

    public JpaAiPlayerEmbeddable(
            UUID id,
            AiPlayer.AiDifficulty difficulty
    ) {
        this.id = id;
        this.difficulty = difficulty;
    }

    // Mapping methods

    public static JpaAiPlayerEmbeddable fromDomain(AiPlayer aiPlayer) {
        return new JpaAiPlayerEmbeddable(
                aiPlayer.playerId().id(),
                aiPlayer.difficulty()
        );
    }

    public AiPlayer toDomain() {
        return new AiPlayer(new PlayerId(id), difficulty);
    }

}
