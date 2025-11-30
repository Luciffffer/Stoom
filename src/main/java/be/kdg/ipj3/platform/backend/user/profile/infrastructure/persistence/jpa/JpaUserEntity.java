package be.kdg.ipj3.platform.backend.user.profile.infrastructure.persistence.jpa;

import be.kdg.ipj3.platform.backend.user.profile.domain.Email;
import be.kdg.ipj3.platform.backend.user.profile.domain.User;
import be.kdg.ipj3.platform.backend.user.profile.domain.UserId;
import jakarta.persistence.*;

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
    @Column(nullable = false)
    private String firstName;
    @Column(nullable = false)
    private String lastName;
    @Version
    private Long version;  // <-- add this

    @OneToOne(cascade = CascadeType.ALL, orphanRemoval = true)
    @JoinColumn(name = "id")
    private JpaProfileEntity profile;

    protected JpaUserEntity() {
    } // For JPA

    public JpaUserEntity(UUID id, String email, String username, String firstName, String lastName) {
        this.id = id;
        this.email = email;
        this.username = username;
        this.firstName = firstName;
        this.lastName = lastName;
    }


    public static JpaUserEntity fromDomain(User user) {
        JpaUserEntity jpaUserEntity = new JpaUserEntity(
                user.getUserId().id(),
                user.getEmail().email(),
                user.getUsername(),
                user.getFirstName(),
                user.getLastName()
        );

        JpaProfileEntity jpaProfileEntity = JpaProfileEntity.fromDomain(
                user.getUserId().id(),
                user.getProfile()
        );

        jpaUserEntity.setProfile(jpaProfileEntity);
        return jpaUserEntity;
    }

    public User toDomain() {
        return new User(
                new UserId(this.id),
                new Email(this.email),
                this.username,
                this.firstName,
                this.lastName,
                this.profile.toDomain()
        );
    }

    public void setProfile(JpaProfileEntity profile) {
        this.profile = profile;
    }
}
