package be.kdg.ipj3.chess.backend.domain.user;

import org.jmolecules.ddd.annotation.AggregateRoot;
import org.jmolecules.ddd.annotation.Identity;

import java.net.URI;

/**
 * Read Only Projected User for displaying basic user information.
 * Eventual consistency is acceptable here to prevent too many queries.
 */
@AggregateRoot
public class User extends be.kdg.ipj3.chess.backend.domain.AggregateRoot {

    @Identity
    private final UserId id;

    private String displayName;
    private URI profilePictureUrl;

    public User(
            final UserId id,
            final String displayName,
            final URI profilePictureUrl
    ) {
        this.id = id;
        this.displayName = displayName;
        this.profilePictureUrl = profilePictureUrl;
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

        if (profilePictureUrl == null) {
            throw new IllegalArgumentException("Profile picture URL cannot be null");
        }

        // Since this is a projection, no further validation is needed

        this.displayName = displayName;
        this.profilePictureUrl = profilePictureUrl;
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

}
