package be.kdg.ipj3.platform.backend.user.profile.domain;

import org.jmolecules.ddd.annotation.AggregateRoot;
import org.jmolecules.ddd.annotation.Identity;

@AggregateRoot
public class User {
    // Same ID as keycloak user ID
    @Identity
    private final UserId userId;
    private String email;

    private User(UserId userId, String email) {
        this.userId = userId;
        this.email = email;
    }

    public static User create(UserId userId, String email) {
        return new User(userId, email);
    }

    public void sync(String email) {
        if (!this.email.equals(email)) {
            this.email = email;
            // TODO: Maybe send an event for Mohamed's analytics?
        }
    }

    public UserId getUserId() {
        return userId;
    }

    public String getEmail() {
        return email;
    }
}
