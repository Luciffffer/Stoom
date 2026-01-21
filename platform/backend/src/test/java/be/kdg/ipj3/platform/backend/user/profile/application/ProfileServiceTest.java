package be.kdg.ipj3.platform.backend.user.profile.application;

import be.kdg.ipj3.platform.backend.common.application.exception.ImageUploadException;
import be.kdg.ipj3.platform.backend.common.application.exception.InvalidFileTypeException;
import be.kdg.ipj3.platform.backend.common.domain.DomainEventPublisher;
import be.kdg.ipj3.platform.backend.common.infrastructure.files.PublicFileManager;
import be.kdg.ipj3.platform.backend.user.profile.application.identity.IdentityProviderSyncService;
import be.kdg.ipj3.platform.backend.user.profile.domain.*;
import be.kdg.ipj3.platform.backend.user.profile.domain.user.Email;
import be.kdg.ipj3.platform.backend.user.profile.domain.user.Name;
import be.kdg.ipj3.platform.backend.user.api.UserId;
import be.kdg.ipj3.platform.backend.user.profile.domain.user.Username;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import static org.assertj.core.api.Assertions.assertThat;

@ExtendWith(MockitoExtension.class)
class ProfileServiceTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private PublicFileManager publicFileManager;

    @Mock
    private IdentityProviderSyncService identityProviderSyncService;

    @Mock
    private DomainEventPublisher domainEventPublisher;

    @InjectMocks
    private ProfileService sut;


    @Test
    void shouldUploadNewAvatarWhenUserHasNone() {
        // Arrange
        UserId userId = UserId.create();
        String email = "bruno@kdg.be";

        User user = User.create(userId, new Email(email), new Username("brunojs"), new Name("Bruno", "User"), 100);

        MockMultipartFile file = new MockMultipartFile(
                "avatar",
                "brunoPic.jpg",
                "image/jpeg",
                "some-image-data".getBytes()
        );

        when(userRepository.findById(userId)).thenReturn(Optional.of(user));

        String expectedPathRegex = "avatars/" + userId.id() + "_\\d+\\.jpg";

        // Act
        sut.updateAvatar(userId, file);

        // Assert
        verify(publicFileManager).uploadFile(
                any(),
                matches(expectedPathRegex),
                eq("image/jpeg")
        );
        verify(publicFileManager, never()).deleteFile(anyString());
        verify(userRepository).save(argThat(u ->
                u.getProfile().getAvatarPath().matches(expectedPathRegex)
        ));
    }


    @Test
    void shouldReplaceAvatarAndDeleteOldFileWhenUserAlreadyHasOne() {
        // Arrange
        UserId userId = UserId.create();
        String oldAvatarPath = "profiles/1111/avatar.png";
        Profile existingProfile = new Profile(oldAvatarPath, "bio", "banner", Visibility.PUBLIC, Visibility.PUBLIC, NotificationPreferences.defaultSettings());
        User user = new User(userId, new Email("alice@kdg.be"), new Username("alicev"), new Name("Alice", "Ve"), existingProfile, 100);

        MockMultipartFile file = new MockMultipartFile(
                "avatar",
                "newAvatar.png",
                "image/png",
                "new-data".getBytes()
        );

        when(userRepository.findById(userId)).thenReturn(Optional.of(user));

        String expectedPathRegex = "avatars/" + userId.id() + "_\\d+\\.png";

        // Act
        sut.updateAvatar(userId, file);

        // Assert
        verify(publicFileManager).deleteFile(oldAvatarPath);
        verify(publicFileManager).uploadFile(any(), matches(expectedPathRegex), eq("image/png"));
        verify(userRepository).save(argThat(u ->
                u.getProfile().getAvatarPath().matches(expectedPathRegex)
        ));
    }


    @Test
    void shouldThrowExceptionWhenFileTypeIsInvalid() {
        // Arrange
        UserId userId = UserId.create();
        User user = User.create(userId, new Email("test@kdg.be"), new Username("test"), new Name("Test", "User"), 100);

        MockMultipartFile file = new MockMultipartFile(
                "avatar",
                "malware.exe",
                null,
                "malicious-data".getBytes()
        );

        when(userRepository.findById(userId)).thenReturn(Optional.of(user));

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
        User user = User.create(userId, new Email("test@kdg.be"), new Username("test"), new Name("Test", "User"), 100);

        MultipartFile file = mock(MultipartFile.class);
        when(file.getContentType()).thenReturn("image/jpeg");
        when(file.getBytes()).thenThrow(new IOException("Disk error"));

        when(userRepository.findById(userId)).thenReturn(Optional.of(user));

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

        Profile profile = new Profile(oldPath, "bio", "banner", Visibility.PUBLIC, Visibility.PUBLIC, NotificationPreferences.defaultSettings());
        User user = new User(userId, new Email("chloe@kdg.be"), new Username("chloeds"), new Name("Chloe", "De"), profile, 100);

        when(userRepository.findById(userId)).thenReturn(Optional.of(user));

        // Act
        sut.removeAvatar(userId);

        // Assert
        verify(publicFileManager).deleteFile(oldPath);
        verify(userRepository).save(argThat(u -> u.getProfile().getAvatarPath() == null));
    }

    @Test
    void shouldUploadNewBannerWhenUserHasNone() {
        // Arrange
        UserId userId = UserId.create();
        String email = "bruno@kdg.be";

        User user = User.create(userId, new Email(email), new Username("brunojs"), new Name("Bruno", "User"), 100);

        MockMultipartFile file = new MockMultipartFile(
                "banner",
                "brunoBanner.jpg",
                "image/jpeg",
                "some-image-data".getBytes()
        );

        when(userRepository.findById(userId)).thenReturn(Optional.of(user));

                String expectedPathRegex = "banners/" + userId.id() + "_\\d+\\.jpg";

        

                // Act

                sut.updateBanner(userId, file);

        

                // Assert

                verify(publicFileManager).uploadFile(

                        any(),

                        matches(expectedPathRegex),

                        eq("image/jpeg")

                );

                verify(publicFileManager, never()).deleteFile(anyString());

                verify(userRepository).save(argThat(u ->

                        u.getProfile().getBannerPath().matches(expectedPathRegex)

                ));

            }

        

        

            @Test

            void shouldReplaceBannerAndDeleteOldFileWhenUserAlreadyHasOne() {

                // Arrange

                UserId userId = UserId.create();

                String oldBannerPath = "profiles/1111/banner.png";

                Profile existingProfile = new Profile("avatar", "bio", oldBannerPath, Visibility.PUBLIC, Visibility.PUBLIC, NotificationPreferences.defaultSettings());

                User user = new User(userId, new Email("alice@kdg.be"), new Username("alicev"), new Name("Alice", "Ve"), existingProfile, 100);

        

                MockMultipartFile file = new MockMultipartFile(

                        "banner",

                        "newBanner.png",

                        "image/png",

                        "new-data".getBytes()

                );

        

                when(userRepository.findById(userId)).thenReturn(Optional.of(user));

        

                String expectedPathRegex = "banners/" + userId.id() + "_\\d+\\.png";

        

                // Act

                sut.updateBanner(userId, file);

        

                // Assert

                verify(publicFileManager).deleteFile(oldBannerPath);

                verify(publicFileManager).uploadFile(any(), matches(expectedPathRegex), eq("image/png"));

                verify(userRepository).save(argThat(u ->

                        u.getProfile().getBannerPath().matches(expectedPathRegex)

                ));

            }

    @Test
    void shouldThrowExceptionWhenBannerFileTypeIsInvalid() {
        // Arrange
        UserId userId = UserId.create();
        User user = User.create(userId, new Email("test@kdg.be"), new Username("test"), new Name("Test", "User"), 100);

        MockMultipartFile file = new MockMultipartFile(
                "banner",
                "malware.exe",
                null,
                "malicious-data".getBytes()
        );

        when(userRepository.findById(userId)).thenReturn(Optional.of(user));

        // Act & Assert
        assertThrows(InvalidFileTypeException.class, () -> {
            sut.updateBanner(userId, file);
        });
        verify(publicFileManager, never()).uploadFile(any(), any(), any());
        verify(userRepository, never()).save(any());
    }

    @Test
    void shouldThrowImageUploadExceptionWhenBannerUploadFails() throws IOException {
        // Arrange
        UserId userId = UserId.create();
        User user = User.create(userId, new Email("test@kdg.be"), new Username("test"), new Name("Test", "User"), 100);

        MultipartFile file = mock(MultipartFile.class);
        when(file.getContentType()).thenReturn("image/jpeg");
        when(file.getBytes()).thenThrow(new IOException("Disk error"));

        when(userRepository.findById(userId)).thenReturn(Optional.of(user));

        // Act & Assert
        assertThrows(ImageUploadException.class, () -> {
            sut.updateBanner(userId, file);
        });
        verify(userRepository, never()).save(any());
    }

    @Test
    void shouldRemoveBannerAndClearField() {
        UserId userId = UserId.create();
        String oldPath = "profiles/3333/banner.jpg";

        Profile profile = new Profile("avatar", "bio", oldPath, Visibility.PUBLIC, Visibility.PUBLIC, NotificationPreferences.defaultSettings());
        User user = new User(userId, new Email("chloe@kdg.be"), new Username("chloeds"), new Name("Chloe", "De"), profile, 100);

        when(userRepository.findById(userId)).thenReturn(Optional.of(user));

        // Act
        sut.removeBanner(userId);

        // Assert
        verify(publicFileManager).deleteFile(oldPath);
        verify(userRepository).save(argThat(u -> u.getProfile().getBannerPath() == null));
    }

    @Test
    void shouldUpdateUserSettingsAndSyncWithKeycloak() {
        // Arrange
        UserId userId = UserId.create();
        String oldEmail = "old@kdg.be";
        String oldUsername = "oldUser";
        String oldFirstName = "Old";
        String oldLastName = "Name";

        User user = User.create(userId, new Email(oldEmail), new Username(oldUsername), new Name(oldFirstName, oldLastName), 100);

        when(userRepository.findById(userId)).thenReturn(Optional.of(user));

        String newEmail = "new@kdg.be";
        String newUsername = "neo";
        String newFirstName = "Neo";
        String newLastName = "Anderson";
        Visibility newVisibility = Visibility.PRIVATE;

        // Act
        User result = sut.updateUser(userId, newEmail, newUsername, newFirstName, newLastName, Visibility.PRIVATE, Visibility.PUBLIC, NotificationPreferences.defaultSettings());

        // Assert
        assertEquals(newEmail, result.getEmail().email());
        assertEquals(newUsername, result.getUsername().username());
        assertEquals(newFirstName, result.getName().firstName());
        assertEquals(newLastName, result.getName().lastName());
        assertEquals(newVisibility, result.getProfile().getFavouritesVisibility());

        verify(userRepository).save(argThat(u ->
                u.getEmail().email().equals(newEmail) &&
                        u.getUsername().username().equals(newUsername) &&
                        u.getName().firstName().equals(newFirstName) &&
                        u.getName().lastName().equals(newLastName) &&
                        u.getProfile().getFavouritesVisibility() == newVisibility
        ));
        verify(identityProviderSyncService).syncUserWithIdentityProvider(any(User.class));
    }

    @Test
    void shouldNotUpdateOrSyncKeycloakWhenNoChangesAreMade() {
        // Arrange
        UserId userId = UserId.create();
        String email = "old@kdg.be";
        String username = "oldUser";
        String firstName = "Old";
        String lastName = "Name";

        User user = User.create(userId, new Email(email), new Username(username), new Name(firstName, lastName), 100);

        when(userRepository.findById(userId)).thenReturn(Optional.of(user));

        // Act
        User result = sut.updateUser(userId, email, username, firstName, lastName, Visibility.PUBLIC, Visibility.PUBLIC, NotificationPreferences.defaultSettings());

        // Assert
        assertEquals(email, result.getEmail().email());
        assertEquals(username, result.getUsername().username());
        assertEquals(firstName, result.getName().firstName());
        assertEquals(lastName, result.getName().lastName());

        verify(userRepository, never()).save(any());
        verify(identityProviderSyncService, never()).syncUserWithIdentityProvider(any());
    }

    @Test
    void shouldToggleFavoriteListOnlyAndNotCallKeycloak() {
        // Arrange
        UserId userId = UserId.create();
        String email = "old@kdg.be";
        String username = "oldUser";
        String firstName = "Old";
        String lastName = "Name";
        // Favourite visibility is always public initially
        User user = User.create(userId, new Email(email), new Username(username), new Name(firstName, lastName), 100);

        when(userRepository.findById(userId)).thenReturn(Optional.of(user));

        // Act
        User result = sut.updateUser(userId, email, username, firstName, lastName, Visibility.PRIVATE, Visibility.PUBLIC, NotificationPreferences.defaultSettings());

        // Assert
        assertEquals(email, result.getEmail().email());
        assertEquals(username, result.getUsername().username());
        assertEquals(firstName, result.getName().firstName());
        assertEquals(lastName, result.getName().lastName());
        assertEquals(Visibility.PRIVATE, result.getProfile().getFavouritesVisibility());

        verify(userRepository).save(argThat(u -> u.getProfile().getFavouritesVisibility() == Visibility.PRIVATE));
        verify(identityProviderSyncService, never()).syncUserWithIdentityProvider(any());
    }

    @Test
    void shouldUpdateOtherSettingsAlongWithFavoriteToggleAndSyncKeycloak() {
        // Arrange
        UserId userId = UserId.create();
        String oldEmail = "old@kdg.be";
        String oldUsername = "oldUser";
        String oldFirstName = "Old";
        String oldLastName = "Name";

        User user = User.create(userId, new Email(oldEmail), new Username(oldUsername), new Name(oldFirstName, oldLastName), 100);
        when(userRepository.findById(userId)).thenReturn(Optional.of(user));

        String newEmail = "new@kdg.be";
        String newUsername = "neo";
        String newFirstName = "Neo";
        String newLastName = "Anderson";

        // Act
        User result = sut.updateUser(userId, newEmail, newUsername, newFirstName, newLastName, Visibility.PUBLIC,Visibility.PUBLIC, NotificationPreferences.defaultSettings());

        // Assert
        assertEquals(newEmail, result.getEmail().email());
        assertEquals(newUsername, result.getUsername().username());
        assertEquals(newFirstName, result.getName().firstName());
        assertEquals(newLastName, result.getName().lastName());
        assertEquals(Visibility.PUBLIC, result.getProfile().getFavouritesVisibility());

        verify(userRepository).save(argThat(u ->
                u.getEmail().email().equals(newEmail) &&
                        u.getUsername().username().equals(newUsername) &&
                        u.getName().firstName().equals(newFirstName) &&
                        u.getName().lastName().equals(newLastName) &&
                        u.getProfile().getFavouritesVisibility() == Visibility.PUBLIC
        ));
        verify(identityProviderSyncService).syncUserWithIdentityProvider(any(User.class));
    }

    @Test
    void shouldNotChangeWhenSubmittingSameValuesIncludingFavoriteToggle() {
        // Arrange
        UserId userId = UserId.create();
        String email = "old@kdg.be";
        String username = "oldUser";
        String firstName = "Old";
        String lastName = "Name";

        // Favourite visibility is always public initially
        User user = User.create(userId, new Email(email), new Username(username), new Name(firstName, lastName), 100);

        when(userRepository.findById(userId)).thenReturn(Optional.of(user));

        // Act:
        User result = sut.updateUser(userId, email, username, firstName, lastName, Visibility.PUBLIC, Visibility.PUBLIC, NotificationPreferences.defaultSettings());

        // Assert:
        assertEquals(email, result.getEmail().email());
        assertEquals(username, result.getUsername().username());
        assertEquals(firstName, result.getName().firstName());
        assertEquals(lastName, result.getName().lastName());

        verify(userRepository, never()).save(any());
        verify(identityProviderSyncService, never()).syncUserWithIdentityProvider(any());
    }

    @Test
    void shouldToggleAchievementsOnlyAndNotCallKeycloak() {
        // Arrange
        UserId userId = UserId.create();
        String email = "old@kdg.be";
        String username = "oldUser";
        String firstName = "Old";
        String lastName = "Name";
        // Achievements visibility is always public initially
        User user = User.create(userId, new Email(email), new Username(username), new Name(firstName, lastName), 100);

        when(userRepository.findById(userId)).thenReturn(Optional.of(user));

        // Act
        User result = sut.updateUser(userId, email, username, firstName, lastName, Visibility.PUBLIC, Visibility.PRIVATE, NotificationPreferences.defaultSettings());

        // Assert
        assertEquals(email, result.getEmail().email());
        assertEquals(username, result.getUsername().username());
        assertEquals(firstName, result.getName().firstName());
        assertEquals(lastName, result.getName().lastName());
        assertEquals(Visibility.PRIVATE, result.getProfile().getAchievementsVisibility());

        verify(userRepository).save(argThat(u -> u.getProfile().getAchievementsVisibility() == Visibility.PRIVATE));
        verify(identityProviderSyncService, never()).syncUserWithIdentityProvider(any());
    }

    @Test
    void shouldUpdateOtherSettingsAlongWithAchievementsToggleAndSyncKeycloak() {
        // Arrange
        UserId userId = UserId.create();
        String oldEmail = "old@kdg.be";
        String oldUsername = "oldUser";
        String oldFirstName = "Old";
        String oldLastName = "Name";

        User user = User.create(userId, new Email(oldEmail), new Username(oldUsername), new Name(oldFirstName, oldLastName), 100);
        when(userRepository.findById(userId)).thenReturn(Optional.of(user));

        String newEmail = "new@kdg.be";
        String newUsername = "neo";
        String newFirstName = "Neo";
        String newLastName = "Anderson";

        // Act
        User result = sut.updateUser(userId, newEmail, newUsername, newFirstName, newLastName, Visibility.PUBLIC, Visibility.PUBLIC, NotificationPreferences.defaultSettings());

        // Assert
        assertEquals(newEmail, result.getEmail().email());
        assertEquals(newUsername, result.getUsername().username());
        assertEquals(newFirstName, result.getName().firstName());
        assertEquals(newLastName, result.getName().lastName());
        assertEquals(Visibility.PUBLIC, result.getProfile().getAchievementsVisibility());

        verify(userRepository).save(argThat(u ->
                u.getEmail().email().equals(newEmail) &&
                        u.getUsername().username().equals(newUsername) &&
                        u.getName().firstName().equals(newFirstName) &&
                        u.getName().lastName().equals(newLastName) &&
                        u.getProfile().getAchievementsVisibility() == Visibility.PUBLIC
        ));
        verify(identityProviderSyncService).syncUserWithIdentityProvider(any(User.class));
    }

    @Test
    void shouldNotChangeWhenSubmittingSameValuesIncludingAchievementsToggle() {
        // Arrange
        UserId userId = UserId.create();
        String email = "old@kdg.be";
        String username = "oldUser";
        String firstName = "Old";
        String lastName = "Name";

        // Achievements visibility is always public initially
        User user = User.create(userId, new Email(email), new Username(username), new Name(firstName, lastName), 100);

        when(userRepository.findById(userId)).thenReturn(Optional.of(user));

        // Act
        User result = sut.updateUser(userId, email, username, firstName, lastName, Visibility.PUBLIC, Visibility.PUBLIC, NotificationPreferences.defaultSettings());

        // Assert
        assertEquals(email, result.getEmail().email());
        assertEquals(username, result.getUsername().username());
        assertEquals(firstName, result.getName().firstName());
        assertEquals(lastName, result.getName().lastName());

        verify(userRepository, never()).save(any());
        verify(identityProviderSyncService, never()).syncUserWithIdentityProvider(any());
    }

    @Test
    void shouldUpdateNotificationPreferences() {
        // Arrange
        UserId userId = UserId.create();
        String email = "test@kdg.be";
        String username = "testuser";
        User user = User.create(userId, new Email(email), new Username(username), new Name("Test", "User"), 100);

        when(userRepository.findById(userId)).thenReturn(Optional.of(user));

        NotificationPreferences newPreferences = new NotificationPreferences(false, false);

        // Act
        User result = sut.updateUser(userId, email, username, "Test", "User", Visibility.PUBLIC, Visibility.PUBLIC, newPreferences);

        // Assert
        assertFalse(result.getProfile().getNotificationPreferences().inApp());
        assertFalse(result.getProfile().getNotificationPreferences().email());

        verify(userRepository).save(argThat(u ->
                !u.getProfile().getNotificationPreferences().inApp() &&
                        !u.getProfile().getNotificationPreferences().email()
        ));
    }
}