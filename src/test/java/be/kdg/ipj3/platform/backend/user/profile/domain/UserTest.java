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

        // Act
        final User user = User.create(userId, email, username);

        // Assert
        assertNotNull(user);
        assertEquals(userId, user.getUserId());
        assertEquals(email, user.getEmail());
        assertEquals(username, user.getUsername());
    }

    @Test
    void shouldUpdateUserEmailAndUsername() {
        // Arrange
        final UserId userId = new UserId(java.util.UUID.randomUUID());
        final Email email = new Email("test@test.com");
        final String username = "testuser";
        final User user = User.create(userId, email, username);

        // Act
        final String newEmailStr = "newemail@mail.com";
        user.update(newEmailStr, username);

        // Assert
        assertEquals(new Email(newEmailStr), user.getEmail());
        assertEquals(username, user.getUsername());
    }
}