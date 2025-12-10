package be.kdg.ipj3.platform.backend.user.profile.domain;

import org.jmolecules.ddd.annotation.AggregateRoot;
import org.jmolecules.ddd.annotation.Identity;

@AggregateRoot
public class User {
    @Identity
    private final UserId userId;
    private Email email;
    private String username;
    private String firstName;
    private String lastName;
    private Profile profile;

    public User(UserId userId, Email email, String username, String firstName, String lastName, Profile profile) {
        this.userId = userId;
        this.email = email;
        this.firstName = firstName;
        this.lastName = lastName;
        this.username = username;
        this.profile = profile;
    }

    public static User create(
            UserId userId,
            Email email,
            String username,
            String firstName,
            String lastName
    ) {
        Profile profile = Profile.create();
        return new User(userId, email, username, firstName, lastName, profile);
    }

    public boolean update(String email, String username, String firstName, String lastName) {
        final Email newEmail = new Email(email);

        if (this.email.equals(newEmail) && this.username.equals(username) && this.firstName.equals(firstName) && this.lastName.equals(lastName)) {
            return false;
        }

        this.email = newEmail;
        this.username = username;
        this.firstName = firstName;
        this.lastName = lastName;
        return true;
    }

    public UserId getUserId() {
        return userId;
    }

    public Email getEmail() {
        return email;
    }

    public String getUsername() {
        return username;
    }

    public Profile getProfile() {
        return profile;
    }

    public String getFirstName() {
        return firstName;
    }

    public String getLastName() {
        return lastName;
    }

    public void addProfilePicturePath(String filePath) {
        if (filePath == null || filePath.isBlank()) {
            throw new IllegalArgumentException("Profile picture path cannot be empty");
        }
        this.profile.addProfilePicturePath(filePath);
    }

    public void addBannerPicturePath(String filePath) {
        if (filePath == null || filePath.isBlank()) {
            throw new IllegalArgumentException("Banner picture path cannot be empty");
        }
        this.profile.addBannerPicturePath(filePath);
    }

    public void removeProfilePicturePath() {
        this.profile.addProfilePicturePath(null);
    }

    public void removeBannerPicturePath() {
        this.profile.addBannerPicturePath(null);
    }
}