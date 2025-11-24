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

        when(userRepository.findById(userId)).thenReturn(Optional.empty());

        // Act
        sut.update(userId, email.email());

        // Assert
        verify(userRepository).save(argThat(user ->
                user.getUserId().equals(userId) &&
                        user.getEmail().equals(email)
        ));
        verifyNoMoreInteractions(userRepository);
    }

    @Test
    void shouldNotUpdateUserIfNoFieldsChanged() {
        // Arrange

        var userId = UserId.create();
        var email = new Email("test@test.com");

        User existingUser = User.create(userId, email);

        when(userRepository.findById(userId)).thenReturn(Optional.of(existingUser));

        // Act
        sut.update(userId, email.email());

        // Assert
        verify(userRepository, never()).save(any());
    }

    @Test
    void shouldUpdateUserEmailIfChanged() {
        // Arrange
        var userId = UserId.create();
        var oldEmail = new Email("test@test.com");
        var newEmailStr = "lol@lol.com";
        var newEmail = new Email(newEmailStr);

        User existingUser = User.create(userId, oldEmail);

        when(userRepository.findById(userId)).thenReturn(Optional.of(existingUser));

        // Act
        sut.update(userId, newEmailStr);

        // Assert
        verify(userRepository).save(argThat(user ->
                user.getUserId().equals(userId) &&
                        user.getEmail().equals(newEmail)
        ));
        verifyNoMoreInteractions(userRepository);
    }

    @Test
    void shouldThrowWhenUserIdIsNull() {
        var email = "test@example.com";
        assertThrows(NullPointerException.class,
                () -> sut.update(null, email)
        );
        verify(userRepository, never()).save(any());
    }

    @Test
    void shouldThrowWhenEmailIsNull() {
        var userId = UserId.create();
        assertThrows(IllegalArgumentException.class,
                () -> sut.update(userId, null)
        );
        verify(userRepository, never()).save(any());
    }
}