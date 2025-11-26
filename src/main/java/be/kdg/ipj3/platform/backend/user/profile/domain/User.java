package be.kdg.ipj3.platform.backend.user.profile.domain;

import org.jmolecules.ddd.annotation.AggregateRoot;
import org.jmolecules.ddd.annotation.Identity;

@AggregateRoot
public class User {
    @Identity
    private final UserId userId;
    private Email email;
    private String username;

    private User(UserId userId, Email email, String username) {
        this.userId = userId;
        this.email = email;
        this.username = username;
    }

    public static User create(UserId userId, Email email, String username) {
        return new User(userId, email, username);
    }

    public boolean update(String email, String username) {
        final Email newEmail = new Email(email);

        if (this.email.equals(newEmail) && this.username.equals(username)) {
            return false;
        }

        this.email = newEmail;
        this.username = username;
        return true;
    }

    public UserId getUserId() {
        return userId;
    }

    public Email getEmail() {
        return email;
    }

    public String getUsername() { return username; }
}
