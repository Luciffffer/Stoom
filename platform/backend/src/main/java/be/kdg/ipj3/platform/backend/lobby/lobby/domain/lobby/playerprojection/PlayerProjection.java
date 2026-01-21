package be.kdg.ipj3.platform.backend.lobby.lobby.domain.lobby.playerprojection;

import org.jmolecules.ddd.annotation.AggregateRoot;
import org.jmolecules.ddd.annotation.Identity;

// Read only projection of a Player/User

@AggregateRoot
public class PlayerProjection {
    @Identity
    private final PlayerProjectionId playerProjectionId;
    private String username;
    private String avatarUrl;

    public PlayerProjection(final PlayerProjectionId playerProjectionId, final String username, final String avatarUrl) {
        this.playerProjectionId = playerProjectionId;
        this.username = username;
        this.avatarUrl = avatarUrl;
    }

    public void updateData(final String username, final String avatarUrl) {
        // Since this is a projection, no further validation is needed
        // In a real implementation, you might want to add validation here

        if (username == null) {
            throw new IllegalArgumentException("Username cannot be null");
        }
        if (avatarUrl == null) {
            throw new IllegalArgumentException("Avatar URL cannot be null");
        }
        this.username = username;
        this.avatarUrl = avatarUrl;
    }

    public PlayerProjectionId getPlayerProjectionId() {
        return playerProjectionId;
    }

    public String getUsername() {
        return username;
    }

    public String getAvatarUrl() {
        return avatarUrl;
    }
}
