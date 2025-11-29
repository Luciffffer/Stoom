package be.kdg.ipj3.platform.backend.user.profile.domain;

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
        final User user = User.create(userId, email, username, firstName, lastName);

        // Assert
        assertNotNull(user);
        assertEquals(userId, user.getUserId());
        assertEquals(email, user.getEmail());
        assertEquals(username, user.getUsername());
        assertEquals(firstName, user.getFirstName());
        assertEquals(lastName, user.getLastName());
    }

    @Test
    void shouldUpdateUserEmailAndUsername() {
        // Arrange
        final UserId userId = new UserId(java.util.UUID.randomUUID());
        final Email email = new Email("test@test.com");
        final String username = "testuser";
        final String firstName = "Test";
        final String lastName = "User";
        final User user = User.create(userId, email, username, firstName, lastName);

        // Act
        final String newEmailStr = "newemail@mail.com";
        user.update(newEmailStr, username, firstName, lastName);

        // Assert
        assertEquals(new Email(newEmailStr), user.getEmail());
        assertEquals(username, user.getUsername());
        assertEquals(firstName, user.getFirstName());
        assertEquals(lastName, user.getLastName());
    }
}