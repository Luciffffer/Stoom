package be.kdg.ipj3.platform.backend.user.profile.domain;

import be.kdg.ipj3.platform.backend.user.profile.domain.user.Email;
import be.kdg.ipj3.platform.backend.user.profile.domain.user.Name;
import be.kdg.ipj3.platform.backend.user.internalapi.UserId;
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
        final User user = User.create(userId, email, new Username(username), new Name(firstName, lastName), 100);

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
        final User user = User.create(userId, email, new Username(username), new Name(firstName, lastName), 100);


        // Act
        final String newEmailStr = "newemail@mail.com";
        user.update(newEmailStr, username, firstName, lastName);

        // Assert
        assertEquals(new Email(newEmailStr), user.getEmail());
        assertEquals(username, user.getUsername().username());
        assertEquals(firstName, user.getName().firstName());
        assertEquals(lastName, user.getName().lastName());
    }

    @Test
    void shouldAddTokens() {
        // Arrange
        final User user = User.create(new UserId(java.util.UUID.randomUUID()), new Email("user@email.com"), new Username("user"), new Name("Random", "Name"),100);

        // Act
        int newBalance = user.addTokens(50);

        // Assert
        assertEquals(150, newBalance);
        assertEquals(150, user.getTokenBalance());
    }

    @Test
    void shouldDeductTokens() {
        // Arrange
        final User user = User.create(new UserId(java.util.UUID.randomUUID()), new Email("user@email.com"), new Username("user"), new Name("Random", "Name"),100);
        user.addTokens(100);

        // Act
        int newBalance = user.deductTokens(30);

        // Assert
        assertEquals(170, newBalance);
        assertEquals(170, user.getTokenBalance());
    }

    @Test
    void shouldNotAllowDeductingMoreThanBalance() {
        // Arrange
        final User user = User.create(new UserId(java.util.UUID.randomUUID()), new Email("user@email.com"), new Username("user"), new Name("Random", "Name"),100);
        user.addTokens(20);

        // Act & Assert
        Exception exception = assertThrows(IllegalArgumentException.class, () -> user.deductTokens(200));
    }

    @Test
    void shouldNotAllowAddingNegativeTokens() {
        // Arrange
        final User user = User.create(new UserId(java.util.UUID.randomUUID()), new Email("user@email.com"), new Username("user"), new Name("Random", "Name"),100);

        // Act & Assert
        Exception exception = assertThrows(IllegalArgumentException.class, () -> user.addTokens(-10));
    }

    @Test
    void shouldNotAllowDeductingNegativeTokens() {
        // Arrange
        final User user = User.create(new UserId(java.util.UUID.randomUUID()), new Email("user@email.com"), new Username("user"), new Name("Random", "Name"),100);

        // Act & Assert
        Exception exception = assertThrows(IllegalArgumentException.class, () -> user.deductTokens(-10));
    }
}