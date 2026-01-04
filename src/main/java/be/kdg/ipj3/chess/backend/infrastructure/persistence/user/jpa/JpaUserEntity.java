package be.kdg.ipj3.chess.backend.infrastructure.persistence.user.jpa;

import be.kdg.ipj3.chess.backend.domain.user.User;
import be.kdg.ipj3.chess.backend.domain.user.UserId;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.net.URI;
import java.util.UUID;

@Entity
@Table(name = "users")
public class JpaUserEntity {

    @Id
    private UUID id;

    @Column(nullable = false, unique = true)
    private String displayName;

    @Column(nullable = true)
    private String profilePictureUrl;

    @Column(nullable = false)
    private int elo;

    protected JpaUserEntity() {} // For JPA

    public JpaUserEntity(
            final UUID id,
            final String displayName,
            final String profilePictureUrl,
            final int elo
    ) {
        this.id = id;
        this.displayName = displayName;
        this.profilePictureUrl = profilePictureUrl;
        this.elo = elo;
    }

    // Mapping methods

    public static JpaUserEntity fromDomain(User user) {
        return new JpaUserEntity(
                user.getId().value(),
                user.getDisplayName(),
                user.getProfilePictureUrl() == null ? null : user.getProfilePictureUrl().toString(),
                user.getElo()
        );
    }

    public User toDomain() {
        return new User(
                new UserId(this.id),
                this.displayName,
                this.profilePictureUrl == null ? null : URI.create(this.profilePictureUrl),
                this.elo
        );
    }

}
