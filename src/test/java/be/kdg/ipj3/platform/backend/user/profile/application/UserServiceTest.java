package be.kdg.ipj3.platform.backend.user.profile.application;

import be.kdg.ipj3.platform.backend.common.application.exception.ImageUploadException;
import be.kdg.ipj3.platform.backend.common.application.exception.InvalidFileTypeException;
import be.kdg.ipj3.platform.backend.common.infrastructure.files.PublicFileManager;
import be.kdg.ipj3.platform.backend.user.profile.domain.*;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.argThat;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class UserServiceTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private PublicFileManager publicFileManager;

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
        var firstName = "Test";
        var lastName = "User";

        User existingUser = User.create(userId, email, username, firstName, lastName);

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


        User existingUser = User.create(userId, oldEmail, oldUsername, oldFirstName, oldLastName);

        when(userRepository.findById(userId)).thenReturn(Optional.of(existingUser));

        // Act
        sut.update(userId, newEmailStr, newUsername, newFirstName, newLastName);

        // Assert
        verify(userRepository).save(argThat(user ->
                user.getUserId().equals(userId) &&
                        user.getEmail().equals(newEmail) &&
                        user.getUsername().equals(newUsername) &&
                        user.getFirstName().equals(newFirstName) &&
                        user.getLastName().equals(newLastName
                        )));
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

        User user = User.create(userId, email, username, firstName, lastName);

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

    @Test
    void shouldUploadNewAvatarWhenUserHasNone() throws IOException {
        // Arrange
        UserId userId = UserId.create();
        String email = "bruno@kdg.be";

        User user = User.create(userId, new Email(email), "brunojs", "Bruno", "User");

        MockMultipartFile file = new MockMultipartFile(
                "avatar",
                "brunoPic.jpg",
                "image/jpeg",
                "some-image-data".getBytes()
        );

        when(userRepository.findById(userId)).thenReturn(Optional.of(user));

        // Act
        sut.updateAvatar(userId, file);

        // Assert
        verify(publicFileManager).uploadFile(
                any(),
                eq("avatars/22222222-2222-2222-2222-222222222222.jpg"),
                eq("image/jpeg")
        );
        verify(publicFileManager, never()).deleteFile(anyString());
        verify(userRepository).save(argThat(u ->
                u.getProfile().getAvatarPath().equals("avatars/22222222-2222-2222-2222-222222222222.jpg")
        ));
    }

    @Test
    void shouldReplaceAvatarAndDeleteOldFileWhenUserAlreadyHasOne() {
        // Arrange
        UserId userId = UserId.create();
        String oldAvatarPath = "profiles/1111/avatar.png";
        Profile existingProfile = new Profile(oldAvatarPath, "bio", "banner", Visibility.PUBLIC, Visibility.PUBLIC);
        User user = new User(userId, new Email("alice@kdg.be"), "alicev", "Alice", "V", existingProfile);

        MockMultipartFile file = new MockMultipartFile(
                "avatar",
                "newAvatar.png",
                "image/png",
                "new-data".getBytes()
        );

        when(userRepository.findById(userId)).thenReturn(Optional.of(user));

        // Act
        sut.updateAvatar(userId, file);

        // Assert
        verify(publicFileManager).deleteFile(oldAvatarPath);
        verify(publicFileManager).uploadFile(
                any(),
                eq("avatars/test-avatar.png"),
                eq("image/png")
        );
        verify(userRepository).save(argThat(u ->
                u.getProfile().getAvatarPath().equals("avatars/test-avatar.png")
        ));
    }

    @Test
    void shouldThrowExceptionWhenFileTypeIsInvalid() {
        // Arrange
        UserId userId = UserId.create();

        MockMultipartFile file = new MockMultipartFile(
                "avatar",
                "malware.exe",
                null,
                "malicious-data".getBytes()
        );

        // Act & Assert
        assertThrows(InvalidFileTypeException.class, () -> {
            sut.updateAvatar(userId, file);
        });
        verify(publicFileManager, never()).uploadFile(any(), any(), any());
        verify(userRepository, never()).save(any());
    }

    @Test
    void shouldThrowImageUploadExceptionWhenUploadFails() throws IOException {
        // Arrange
        UserId userId = UserId.create();

        MultipartFile file = mock(MultipartFile.class);
        when(file.getContentType()).thenReturn("image/jpeg");
        when(file.getBytes()).thenThrow(new IOException("Disk error"));

        // Act & Assert
        assertThrows(ImageUploadException.class, () -> {
            sut.updateAvatar(userId, file);
        });
        verify(userRepository, never()).save(any());
    }

    @Test
    void shouldRemoveAvatarAndClearField() {
        UserId userId = UserId.create();
        String oldPath = "profiles/3333/avatar.jpg";

        Profile profile = new Profile(oldPath, "bio", "banner", Visibility.PUBLIC, Visibility.PUBLIC);
        User user = new User(userId, new Email("chloe@kdg.be"), "chloeds", "Chloe", "D", profile);

        when(userRepository.findById(userId)).thenReturn(Optional.of(user));

        // Act
        sut.removeAvatar(userId);

        // Assert
        verify(publicFileManager).deleteFile(oldPath);
        verify(userRepository).save(argThat(u -> u.getProfile().getAvatarPath() == null));
    }
}