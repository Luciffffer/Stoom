package be.kdg.ipj3.platform.backend.user.profile.domain;

import be.kdg.ipj3.platform.backend.user.profile.domain.user.Email;
import be.kdg.ipj3.platform.backend.user.profile.domain.user.Name;
import be.kdg.ipj3.platform.backend.user.profile.domain.user.UserId;
import be.kdg.ipj3.platform.backend.user.profile.domain.user.Username;
import org.jmolecules.ddd.annotation.AggregateRoot;
import org.jmolecules.ddd.annotation.Identity;

@AggregateRoot
public class User {
    @Identity
    private final UserId userId;
    private Email email;
    private Username username;
    private Name name;
    private Profile profile;

    public User(UserId userId, Email email, Username username, Name name, Profile profile) {
        this.userId = userId;
        this.email = email;
        this.name = name;
        this.username = username;
        this.profile = profile;
    }

    public static User create(
            UserId userId,
            Email email,
            Username username,
            Name name
    ) {

        Profile profile = Profile.create();
        return new User(userId, email, username, name, profile);
    }

    public boolean update(String email, String username, String firstName, String lastName) {

        final Email newEmail = new Email(email);
        final Name newName = new Name(firstName, lastName);
        final Username newUsername = new Username(username);

        if (this.email.equals(newEmail) && this.username.equals(newUsername) && this.name.equals(newName)) {
            return false;
        }

        this.email = newEmail;
        this.username = newUsername;
        this.name = newName;
        return true;
    }

    public boolean updateProfile(Visibility profileVisibility) {
        if (this.profile.getFavouritesVisibility() == profileVisibility) {
            return false;
        }
        this.profile.setFavouritesVisibility(profileVisibility);
        return true;
    }

    public UserId getUserId() {
        return userId;
    }

    public Email getEmail() {
        return email;
    }

    public Username getUsername() {
        return username;
    }

    public Profile getProfile() {
        return profile;
    }

    public Name getName() {
        return name;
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