package be.kdg.ipj3.platform.backend.user.profile.domain;

import be.kdg.ipj3.platform.backend.user.api.events.UserCreatedEvent;
import be.kdg.ipj3.platform.backend.user.api.events.UserUpdatedEvent;
import be.kdg.ipj3.platform.backend.user.profile.domain.user.Email;
import be.kdg.ipj3.platform.backend.user.profile.domain.user.Name;
import be.kdg.ipj3.platform.backend.user.api.UserId;
import be.kdg.ipj3.platform.backend.user.profile.domain.user.Username;
import org.jmolecules.ddd.annotation.AggregateRoot;
import org.jmolecules.ddd.annotation.Identity;

@AggregateRoot
public class User extends be.kdg.ipj3.platform.backend.common.domain.AggregateRoot {
    @Identity
    private final UserId userId;
    private Email email;
    private Username username;
    private Name name;
    private final Profile profile;
    private int tokenBalance;

    public User(final UserId userId, final Email email, final Username username, final Name name, final Profile profile, final int tokenBalance) {
        this.userId = userId;
        this.email = email;
        this.name = name;
        this.username = username;
        this.profile = profile;
        this.tokenBalance = tokenBalance;
    }

    public static User create(
            final UserId userId,
            final Email email,
            final Username username,
            final Name name,
            final int tokenBalance
    ) {

        Profile profile = Profile.create();

        User user = new User(userId, email, username, name, profile, tokenBalance);

        user.addDomainEvent(new UserCreatedEvent(
                userId.id(),
                username.username(),
                profile.getAvatarPath()
        ));

        return user;
    }

    public boolean update(final String email, final String username, final String firstName, final String lastName) {

        final Email newEmail = new Email(email);
        final Name newName = new Name(firstName, lastName);
        final Username newUsername = new Username(username);

        if (this.email.equals(newEmail) && this.username.equals(newUsername) && this.name.equals(newName)) {
            return false;
        }

        this.email = newEmail;
        this.username = newUsername;
        this.name = newName;

        addDomainEvent(new UserUpdatedEvent(
                this.userId.id(),
                this.username.username(),
                this.profile.getAvatarPath()
        ));
        return true;
    }

    public boolean updateProfile(final Visibility profileVisibility, final Visibility achievementsVisibility, NotificationPreferences notificationPreferences) {
        boolean updated = false;
        if (this.profile.getFavouritesVisibility() != profileVisibility) {
            this.profile.setFavouritesVisibility(profileVisibility);
            updated = true;
        }

        if (this.profile.getAchievementsVisibility() != achievementsVisibility) {
            this.profile.setAchievementsVisibility(achievementsVisibility);
            updated = true;
        }

        if (this.profile.getNotificationPreferences() == null || !this.profile.getNotificationPreferences().equals(notificationPreferences)) {
            this.profile.setNotificationPreferences(notificationPreferences);
            updated = true;
        }

        if (updated) {
            addDomainEvent(new UserUpdatedEvent(
                    this.userId.id(),
                    this.username.username(),
                    this.profile.getAvatarPath()
            ));
        }
        return updated;
    }

    public int addTokens(int amount) {
        if (amount <= 0) {
            throw new IllegalArgumentException("Amount must be positive");
        }
        this.tokenBalance += amount;
        return this.tokenBalance;
    }

    public int deductTokens(int amount) {
        if (amount <= 0) {
            throw new IllegalArgumentException("Amount must be positive");
        }
        if (this.tokenBalance < amount) {
            throw new IllegalArgumentException("Insufficient token balance");
        }
        this.tokenBalance -= amount;
        return this.tokenBalance;
    }

    public int getTokenBalance() {
        return tokenBalance;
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
        addDomainEvent(new UserUpdatedEvent(
                this.userId.id(),
                this.username.username(),
                this.profile.getAvatarPath()
        ));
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