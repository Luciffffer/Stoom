package be.kdg.ipj3.platform.backend.user.profile.domain;

import be.kdg.ipj3.platform.backend.user.profile.domain.user.Email;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class EmailTest {


    @Test
    void shouldFailToCreateEmailWithInvalidFormat() {

        // Act & Assert
        assertThrows(IllegalArgumentException.class, () -> {
            new Email("invalid-email");
        });
    }

    @Test
    void shouldCreateEmailWithValidFormat() {
        // Arrange
        String validEmail = "test@test.com";

        // Act
        Email email = new Email(validEmail);

        // Assert
        assertEquals(validEmail, email.email());
    }
}