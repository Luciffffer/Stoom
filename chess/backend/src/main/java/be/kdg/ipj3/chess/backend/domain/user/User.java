package be.kdg.ipj3.chess.backend.domain.user;

import be.kdg.ipj3.chess.backend.domain.user.events.EloUpdatedEvent;
import org.jmolecules.ddd.annotation.AggregateRoot;
import org.jmolecules.ddd.annotation.Identity;

import java.net.URI;

/**
 * Projected User for displaying basic user information and storing elo ratings.
 * Eventual consistency is acceptable here to prevent too many queries.
 */
@AggregateRoot
public class User extends be.kdg.ipj3.chess.backend.domain.AggregateRoot {

    @Identity
    private final UserId id;

    private String displayName;
    private URI profilePictureUrl;

    private int elo;

    public User(
            final UserId userId,
            final String displayName,
            final URI profilePictureUrl
    ) {
        // Default of 1000 starting elo
        this(userId, displayName, profilePictureUrl, 1000);
    }

    public User(
            final UserId id,
            final String displayName,
            final URI profilePictureUrl,
            final int elo
    ) {
        this.id = id;
        this.displayName = displayName;
        this.profilePictureUrl = profilePictureUrl;
        this.elo = elo;
    }

    // Setters & Updaters

    public void updateData(
            final String displayName,
            final URI profilePictureUrl
    ) {
        // Validate changes
        if (displayName == null) {
            throw new IllegalArgumentException("Display name cannot be null");
        }

        // Since this is a projection, no further validation is needed

        this.displayName = displayName;
        this.profilePictureUrl = profilePictureUrl;
    }

    public void applyNewElo(int newElo) {
        if (newElo < 100) {
            this.elo = 100; // Minimum elo
            return;
        }
        var oldElo = this.elo;
        this.elo = newElo;

        // Raise event
        this.addDomainEvent(new EloUpdatedEvent(
                this.id,
                oldElo,
                newElo
        ));
    }

    // Getters

    public UserId getId() {
        return id;
    }

    public String getDisplayName() {
        return displayName;
    }

    public URI getProfilePictureUrl() {
        return profilePictureUrl;
    }

    public int getElo() {
        return elo;
    }

}
