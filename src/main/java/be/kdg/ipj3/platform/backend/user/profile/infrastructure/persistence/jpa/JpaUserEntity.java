package be.kdg.ipj3.platform.backend.user.profile.infrastructure.persistence.jpa;

import be.kdg.ipj3.platform.backend.user.profile.domain.user.Email;
import be.kdg.ipj3.platform.backend.user.profile.domain.user.Name;
import be.kdg.ipj3.platform.backend.user.profile.domain.User;
import be.kdg.ipj3.platform.backend.user.internalapi.UserId;
import be.kdg.ipj3.platform.backend.user.profile.domain.user.Username;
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

    @Column(nullable = false)
    private int tokenBalance;

    @OneToOne(cascade = CascadeType.ALL, orphanRemoval = true)
    @JoinColumn(name = "id")
    private JpaProfileEntity profile;

    protected JpaUserEntity() {
    } // For JPA

    public JpaUserEntity(UUID id, String email, String username, String firstName, String lastName, int tokenBalance) {
        this.id = id;
        this.email = email;
        this.username = username;
        this.firstName = firstName;
        this.lastName = lastName;
        this.tokenBalance = tokenBalance;
    }


    public static JpaUserEntity fromDomain(User user) {
        JpaUserEntity jpaUserEntity = new JpaUserEntity(
                user.getUserId().id(),
                user.getEmail().email(),
                user.getUsername().username(),
                user.getName().firstName(),
                user.getName().lastName(),
                user.getTokenBalance()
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
                new Username(this.username),
                new Name(this.firstName, this.lastName),
                this.profile.toDomain(),
                this.tokenBalance
        );
    }

    public void setProfile(JpaProfileEntity profile) {
        this.profile = profile;
    }
}
