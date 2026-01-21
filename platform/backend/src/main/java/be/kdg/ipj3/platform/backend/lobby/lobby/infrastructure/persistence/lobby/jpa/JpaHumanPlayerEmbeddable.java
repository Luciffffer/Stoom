package be.kdg.ipj3.platform.backend.lobby.lobby.infrastructure.persistence.lobby.jpa;

import be.kdg.ipj3.platform.backend.lobby.lobby.domain.lobby.player.HumanPlayer;
import be.kdg.ipj3.platform.backend.lobby.lobby.domain.lobby.player.PlayerId;
import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;

import java.util.UUID;

@Embeddable
public class JpaHumanPlayerEmbeddable {

    @Column(name = "user_id", nullable = false)
    private UUID id;

    @Column(name = "is_ready", nullable = false)
    private boolean isReady;

    public JpaHumanPlayerEmbeddable() {
    } // For JPA

    public JpaHumanPlayerEmbeddable(UUID id, boolean isReady) {
        this.id = id;
        this.isReady = isReady;
    }

    // Mapping methods

    public static JpaHumanPlayerEmbeddable fromDomain(HumanPlayer humanPlayer) {

        return new JpaHumanPlayerEmbeddable(
                humanPlayer.getPlayerId().id(),
                humanPlayer.getIsReady()
        );
    }

    public HumanPlayer toDomain() {
        return new HumanPlayer(
                new PlayerId(this.id),
                this.isReady
        );
    }
}
