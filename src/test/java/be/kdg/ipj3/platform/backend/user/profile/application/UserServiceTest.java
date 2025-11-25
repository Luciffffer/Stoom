package be.kdg.ipj3.platform.backend.user.profile.application;

import be.kdg.ipj3.platform.backend.user.profile.domain.Email;
import be.kdg.ipj3.platform.backend.user.profile.domain.User;
import be.kdg.ipj3.platform.backend.user.profile.domain.UserId;
import be.kdg.ipj3.platform.backend.user.profile.domain.UserRepository;
import be.kdg.ipj3.platform.backend.user.profile.domain.exception.NotFoundException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.argThat;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class UserServiceTest {

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private UserService sut;

    @Test
    void shouldAddNewUserIfNotExists() {
        // Arrange

        var userId = UserId.create();
        var email = new Email("test@test.com");
        var username = "testuser";

        when(userRepository.findById(userId)).thenReturn(Optional.empty());

        // Act
        sut.update(userId, email.email(), username);

        // Assert
        verify(userRepository).save(argThat(user ->
                user.getUserId().equals(userId) &&
                        user.getEmail().equals(email) &&
                        user.getUsername().equals(username)
        ));
        verifyNoMoreInteractions(userRepository);
    }

    @Test
    void shouldNotUpdateUserIfNoFieldsChanged() {
        // Arrange

        var userId = UserId.create();
        var email = new Email("test@test.com");
        var username = "testuser";

        User existingUser = User.create(userId, email, username);

        when(userRepository.findById(userId)).thenReturn(Optional.of(existingUser));

        // Act
        sut.update(userId, email.email(), username);

        // Assert
        verify(userRepository, never()).save(any());
    }

    @Test
    void shouldUpdateUserEmailAndUsernameIfChanged() {
        // Arrange
        var userId = UserId.create();
        var oldUsername = "testuser";
        var newUsername = "testuserchanged";
        var oldEmail = new Email("test@test.com");
        var newEmailStr = "lol@lol.com";
        var newEmail = new Email(newEmailStr);

        User existingUser = User.create(userId, oldEmail, oldUsername);

        when(userRepository.findById(userId)).thenReturn(Optional.of(existingUser));

        // Act
        sut.update(userId, newEmailStr, newUsername);

        // Assert
        verify(userRepository).save(argThat(user ->
                user.getUserId().equals(userId) &&
                        user.getEmail().equals(newEmail) &&
                        user.getUsername().equals(newUsername)
        ));
        verifyNoMoreInteractions(userRepository);
    }

    @Test
    void shouldThrowWhenUserIdIsNull() {
        var email = "test@example.com";
        var username = "testuser";
        assertThrows(NullPointerException.class,
                () -> sut.update(null, email, username)
        );
        verify(userRepository, never()).save(any());
    }

    @Test
    void shouldThrowWhenEmailIsNull() {
        var userId = UserId.create();
        var username = "testuser";
        assertThrows(IllegalArgumentException.class,
                () -> sut.update(userId, null, username)
        );
        verify(userRepository, never()).save(any());
    }

    @Test
    void shouldThrowWhenUsernameIsNull() {
        var userId = UserId.create();
        var email = "test@example.com";
        assertThrows(IllegalArgumentException.class,
                () -> sut.update(userId,email, null)
        );
        verify(userRepository, never()).save(any());
    }
}