package be.kdg.ipj3.platform.backend.user.profile.domain;

import be.kdg.ipj3.platform.backend.user.profile.domain.user.Email;
import be.kdg.ipj3.platform.backend.user.profile.domain.user.Name;
import be.kdg.ipj3.platform.backend.user.profile.domain.user.UserId;
import be.kdg.ipj3.platform.backend.user.profile.domain.user.Username;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class UserTest {

    @Test
    void shouldCreateUser() {
        // Arrange
        final UserId userId = new UserId(java.util.UUID.randomUUID());
        final Email email = new Email("test@test.com");
        final String username = "testuser";
        final String firstName = "Test";
        final String lastName = "User";

        // Act
        final User user = User.create(userId, email, new Username(username), new Name(firstName, lastName));

        // Assert
        assertNotNull(user);
        assertEquals(userId, user.getUserId());
        assertEquals(email, user.getEmail());
        assertEquals(username, user.getUsername().username());
        assertEquals(firstName, user.getName().firstName());
        assertEquals(lastName, user.getName().lastName());
    }

    @Test
    void shouldUpdateUserEmailAndUsername() {
        // Arrange
        final UserId userId = new UserId(java.util.UUID.randomUUID());
        final Email email = new Email("test@test.com");
        final String username = "testuser";
        final String firstName = "Test";
        final String lastName = "User";
        final User user = User.create(userId, email, new Username(username), new Name(firstName, lastName));

        // Act
        final String newEmailStr = "newemail@mail.com";
        user.update(newEmailStr, username, firstName, lastName);

        // Assert
        assertEquals(new Email(newEmailStr), user.getEmail());
        assertEquals(username, user.getUsername().username());
        assertEquals(firstName, user.getName().firstName());
        assertEquals(lastName, user.getName().lastName());
    }
}