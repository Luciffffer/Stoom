package be.kdg.ipj3.platform.backend.lobby.lobby.infrastructure.persistence.playerprojection.jpa;

import be.kdg.ipj3.platform.backend.lobby.lobby.domain.lobby.playerprojection.PlayerProjection;
import be.kdg.ipj3.platform.backend.lobby.lobby.domain.lobby.playerprojection.PlayerProjectionId;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.util.UUID;

@Entity
@Table(name = "lobby_player_projections")
public class JpaPlayerProjectionEntity {
    @Id
    private UUID id;

    @Column(nullable = false)
    private String username;

    @Column(nullable = false)
    private String avatarUrl;

    protected JpaPlayerProjectionEntity() {
    } // for JPA

    public PlayerProjection toDomain() {
        return new PlayerProjection(
                new PlayerProjectionId(id),
                username,
                avatarUrl
        );
    }

    public JpaPlayerProjectionEntity(UUID id, String username, String avatarUrl) {
        this.id = id;
        this.username = username;
        this.avatarUrl = avatarUrl;
    }

    public static JpaPlayerProjectionEntity fromDomain(PlayerProjection playerProjection) {
        return new JpaPlayerProjectionEntity(
                playerProjection.getPlayerProjectionId().id(),
                playerProjection.getUsername(),
                playerProjection.getAvatarUrl()
        );
    }
}