package be.kdg.ipj3.platform.backend.user.profile.domain;

import org.jmolecules.ddd.annotation.AggregateRoot;
import org.jmolecules.ddd.annotation.Identity;

@AggregateRoot
public class User {
    @Identity
    private final UserId userId;
    private Email email;

    private User(UserId userId, Email email) {
        this.userId = userId;
        this.email = email;
    }

    public static User create(UserId userId, Email email) {
        return new User(userId, email);
    }

    public boolean update(String email) {
        final Email newEmail = new Email(email);

        if (this.email.equals(newEmail)) {
            return false;
        }

        this.email = newEmail;
        return true;
    }

    public UserId getUserId() {
        return userId;
    }

    public Email getEmail() {
        return email;
    }
}
