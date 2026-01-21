package be.kdg.ipj3.anticorruptionlayer.domain.gameregistration;

import org.jmolecules.ddd.annotation.AggregateRoot;
import org.jmolecules.ddd.annotation.Identity;

import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;

@AggregateRoot
public class GameRegistration {
    @Identity
    private final GameRegistrationId registrationId;
    private final List<Achievement> achievements;
    private final Timestamp registrationTimestamp;
    private final String pictureUrl;

    public GameRegistration(
            final GameRegistrationId registrationId,
            final List<Achievement> achievements,
            final Timestamp registrationTimestamp,
            final String pictureUrl
    ) {
        this.registrationId = registrationId;
        this.achievements = new ArrayList<>(achievements);
        this.registrationTimestamp = registrationTimestamp;
        this.pictureUrl = pictureUrl;
    }


    public static GameRegistration create(
            final GameRegistrationId registrationId,
            final List<Achievement> achievements,
            final Timestamp registrationTimestamp,
            final String pictureUrl
    ) {
        return new GameRegistration(registrationId, achievements, registrationTimestamp, pictureUrl);
    }

    public GameRegistrationId getRegistrationId() {
        return registrationId;
    }


    public Timestamp getRegistrationTimestamp() {
        return registrationTimestamp;
    }

    public String getPictureUrl() {
        return pictureUrl;
    }

    public List<Achievement> getAchievements() {
        return achievements;
    }
}
