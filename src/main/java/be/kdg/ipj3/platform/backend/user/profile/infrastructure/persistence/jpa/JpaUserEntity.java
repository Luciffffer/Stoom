package be.kdg.ipj3.platform.backend.user.profile.infrastructure.persistence.jpa;

import be.kdg.ipj3.platform.backend.user.profile.domain.Email;
import be.kdg.ipj3.platform.backend.user.profile.domain.User;
import be.kdg.ipj3.platform.backend.user.profile.domain.UserId;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.util.UUID;

@Entity
@Table(name = "users")
public class JpaUserEntity {
    @Id
    private UUID id;
    @Column(nullable = false)
    private String email;
    @Column(nullable = false)
    private String username;

    protected JpaUserEntity() {
    } // For JPA

    public JpaUserEntity(UUID id, String email, String username) {
        this.id = id;
        this.email = email;
        this.username = username;
    }

    public static JpaUserEntity fromDomain(User user) {
        return new JpaUserEntity(user.getUserId().id(), user.getEmail().email(), user.getUsername());
    }

    public User toDomain() {
        return User.create(new UserId(id), new Email(email), username);
    }
}
