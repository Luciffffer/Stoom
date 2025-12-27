package be.kdg.ipj3.anticorruptionlayer.infrastructure.persistence.gameregistration.jpa;

import be.kdg.ipj3.anticorruptionlayer.domain.Achievement;
import be.kdg.ipj3.anticorruptionlayer.domain.AchievementId;
import be.kdg.ipj3.anticorruptionlayer.domain.GameRegistration;
import be.kdg.ipj3.anticorruptionlayer.domain.GameRegistrationId;
import jakarta.persistence.*;

import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Entity
@Table(name = "game_registrations")
public class JpaGameRegistrationEntity {
    @Id
    private UUID id;

    @Column(nullable = false)
    private String frontendUrl;

    @ElementCollection(fetch = FetchType.EAGER)
    @CollectionTable(
            name = "game_achievements",
            joinColumns = @JoinColumn(name = "game_registration_id")
    )
    private List<JpaAchievement> achievements = new ArrayList<>();

    @Column(nullable = false)
    private Timestamp registrationTimestamp;

    @Column(nullable = false)
    private String pictureUrl;

    protected JpaGameRegistrationEntity() {
    }

    public JpaGameRegistrationEntity(
            UUID id,
            String frontendUrl,
            List<JpaAchievement> achievements,
            Timestamp registrationTimestamp,
            String pictureUrl
    ) {
        this.id = id;
        this.frontendUrl = frontendUrl;
        this.achievements = achievements;
        this.registrationTimestamp = registrationTimestamp;
        this.pictureUrl = pictureUrl;
    }

    public static JpaGameRegistrationEntity fromDomain(GameRegistration gameRegistration) {
        List<JpaAchievement> jpaAchievements = gameRegistration.getAchievements().stream()
                .map(a -> new JpaAchievement(
                        a.getId().value(),
                        a.getName(),
                        a.getDescription(),
                        a.getIconPath()
                ))
                .collect(Collectors.toList());

        return new JpaGameRegistrationEntity(
                gameRegistration.getRegistrationId().value(),
                gameRegistration.getFrontendUrl(),
                jpaAchievements,
                gameRegistration.getRegistrationTimestamp(),
                gameRegistration.getPictureUrl()
        );
    }

    public GameRegistration toDomain() {
        List<Achievement> domainAchievements = this.achievements.stream()
                .map(a -> new Achievement(
                        new AchievementId(a.getCode()),
                        a.getName(),
                        a.getDescription(),
                        a.getIconUrl()
                ))
                .collect(Collectors.toList());

        return new GameRegistration(
                new GameRegistrationId(this.id),
                this.frontendUrl,
                domainAchievements,
                this.registrationTimestamp,
                this.pictureUrl
        );
    }
}
