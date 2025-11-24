package be.kdg.ipj3.platform.backend.user.profile.domain;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class UserTest {

    @Test
    void shouldCreateUser() {

        // Arrange

        final UserId userId = new UserId(java.util.UUID.randomUUID());
        final Email email = new Email("test@test.com");

        // Act

        final User user = User.create(userId, email);

        // Assert
        assertNotNull(user);
        assertEquals(userId, user.getUserId());
        assertEquals(email, user.getEmail());
    }

    @Test
    void shouldUpdateUserEmail() {

        // Arrange

        final UserId userId = new UserId(java.util.UUID.randomUUID());
        final Email email = new Email("test@test.com");
        final User user = User.create(userId, email);

        // Act
        final String newEmailStr = "newemail@mail.com";
        user.update(newEmailStr);

        // Assert
        assertEquals(new Email(newEmailStr), user.getEmail());
    }
}