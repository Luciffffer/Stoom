package be.kdg.ipj3.platform.backend.user.profile.application;

import be.kdg.ipj3.platform.backend.common.domain.DomainEventPublisher;
import be.kdg.ipj3.platform.backend.common.infrastructure.files.PublicFileManager;
import be.kdg.ipj3.platform.backend.user.profile.domain.user.Email;
import be.kdg.ipj3.platform.backend.user.profile.domain.User;
import be.kdg.ipj3.platform.backend.user.profile.domain.user.Name;
import be.kdg.ipj3.platform.backend.user.api.UserId;
import be.kdg.ipj3.platform.backend.user.profile.domain.UserRepository;
import be.kdg.ipj3.platform.backend.user.profile.domain.user.Username;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class UserServiceTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private PublicFileManager publicFileManager;

    @Mock
    private DomainEventPublisher domainEventPublisher;

    @InjectMocks
    private UserService sut;

    @Test
    void shouldAddNewUserIfNotExists() {
        // Arrange

        var userId = UserId.create();
        var email = new Email("test@test.com");
        var username = "testuser";
        var firstName = "Test";
        var lastName = "User";

        when(userRepository.findById(userId)).thenReturn(Optional.empty());

        // Act
        sut.update(userId, email.email(), username, firstName, lastName);

        // Assert
        verify(userRepository).save(argThat(user ->
                user.getUserId().equals(userId) &&
                        user.getEmail().equals(email) &&
                        user.getUsername().username().equals(username)
        ));
        verifyNoMoreInteractions(userRepository);
    }

    @Test
    void shouldNotUpdateUserIfNoFieldsChanged() {
        // Arrange

        var userId = UserId.create();
        var email = new Email("test@test.com");
        var username = "testuser";
        var firstName = "Test";
        var lastName = "User";

        User existingUser = User.create(userId, email, new Username(username), new Name(firstName, lastName), 100);

        when(userRepository.findById(userId)).thenReturn(Optional.of(existingUser));

        // Act
        sut.update(userId, email.email(), username, firstName, lastName);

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

        var oldFirstName = "Test";
        var newFirstName = "TestChanged";
        var oldLastName = "User";
        var newLastName = "UserChanged";

        User existingUser = User.create(userId, oldEmail, new Username(oldUsername), new Name(oldFirstName, oldLastName), 100);

        when(userRepository.findById(userId)).thenReturn(Optional.of(existingUser));

        // Act
        sut.update(userId, newEmailStr, newUsername, newFirstName, newLastName);

        // Assert
        verify(userRepository).save(argThat(user ->
                user.getUserId().equals(userId) &&
                        user.getEmail().equals(newEmail) &&
                        user.getUsername().username().equals(newUsername) &&
                        user.getName().firstName().equals(newFirstName) &&
                        user.getName().lastName().equals(newLastName)
        ));
        verifyNoMoreInteractions(userRepository);
    }

    @Test
    void shouldThrowWhenUserIdIsNull() {
        var email = "test@example.com";
        var username = "testuser";
        var firstName = "Test";
        var lastName = "User";
        assertThrows(NullPointerException.class,
                () -> sut.update(null, email, username, firstName, lastName)
        );
        verify(userRepository, never()).save(any());
    }

    @Test
    void shouldThrowWhenEmailIsNull() {
        var userId = UserId.create();
        var username = "testuser";
        var firstName = "Test";
        var lastName = "User";
        assertThrows(IllegalArgumentException.class,
                () -> sut.update(userId, null, username, firstName, lastName)
        );
        verify(userRepository, never()).save(any());
    }

    @Test
    void shouldThrowWhenUsernameIsNull() {
        var userId = UserId.create();
        var email = "test@example.com";
        var firstName = "Test";
        var lastName = "User";

        assertThrows(IllegalArgumentException.class,
                () -> sut.update(userId, email, null, firstName, lastName)
        );

        verify(userRepository, never()).save(any());
    }

    @Test
    void shouldThrowWhenFirstNameIsNull() {
        var userId = UserId.create();
        var email = "test@example.com";
        var username = "testuser";
        var lastName = "User";

        assertThrows(IllegalArgumentException.class,
                () -> sut.update(userId, email, username, null, lastName)
        );

        verify(userRepository, never()).save(any());
    }

    @Test
    void shouldThrowWhenLastNameIsNull() {
        var userId = UserId.create();
        var email = "test@example.com";
        var username = "testuser";
        var firstName = "Test";

        assertThrows(IllegalArgumentException.class,
                () -> sut.update(userId, email, username, firstName, null)
        );

        verify(userRepository, never()).save(any());
    }

    @Test
    void shouldReturnUserWhenExists() {
        // Arrange
        var userId = UserId.create();
        var email = new Email("test@test.com");
        var username = "jiri";
        var firstName = "Jiri";
        var lastName = "Van Steen";

        User user = User.create(userId, email, new Username(username), new Name(firstName, lastName), 100);

        when(userRepository.findById(userId)).thenReturn(Optional.of(user));

        // Act
        var result = sut.getById(userId);

        // Assert
        verify(userRepository).findById(userId);
        verifyNoMoreInteractions(userRepository);
        assert result == user;  // identity check
    }

    @Test
    void shouldThrowWhenUserNotFound() {
        // Arrange
        var userId = UserId.create();

        when(userRepository.findById(userId)).thenReturn(Optional.empty());

        // Act + Assert
        assertThrows(RuntimeException.class,
                () -> sut.getById(userId)
        );

        verify(userRepository).findById(userId);
        verifyNoMoreInteractions(userRepository);
    }

    // region searchUsersWithRelationship

    @Test
    void searchUsersWithRelationshipShouldReturnEmptyListForEmptyQuery() {
        // Arrange
        var requestingUserId = UserId.create();

        // Act
        var result = sut.searchUsersWithRelationship("", requestingUserId, publicFileManager, id -> null);

        // Assert
        assert result.isEmpty();
        verify(userRepository, never()).searchUsersWithRelationship(anyString(), any());
    }

    @Test
    void searchUsersWithRelationshipShouldReturnEmptyListForNullQuery() {
        // Arrange
        var requestingUserId = UserId.create();

        // Act
        var result = sut.searchUsersWithRelationship(null, requestingUserId, publicFileManager, id -> null);

        // Assert
        assert result.isEmpty();
        verify(userRepository, never()).searchUsersWithRelationship(anyString(), any());
    }

    // endregion
}