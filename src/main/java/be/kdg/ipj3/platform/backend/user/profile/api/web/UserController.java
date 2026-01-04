package be.kdg.ipj3.platform.backend.user.profile.api.web;

import be.kdg.ipj3.platform.backend.common.api.security.AuthenticatedUserProvider;
import be.kdg.ipj3.platform.backend.user.api.dtos.CosmeticDto;
import be.kdg.ipj3.platform.backend.user.api.dtos.CosmeticTypeDto;
import be.kdg.ipj3.platform.backend.user.api.UserCosmeticApi;
import be.kdg.ipj3.platform.backend.user.profile.api.web.dtos.EditUserDto;
import be.kdg.ipj3.platform.backend.user.profile.api.web.dtos.UserDto;
import be.kdg.ipj3.platform.backend.user.profile.api.web.dtos.UserSearchResultDto;
import be.kdg.ipj3.platform.backend.common.infrastructure.files.PublicFileManager;
import be.kdg.ipj3.platform.backend.user.profile.application.ProfileService;
import be.kdg.ipj3.platform.backend.user.profile.application.UserService;
import be.kdg.ipj3.platform.backend.user.profile.domain.NotificationPreferences;
import be.kdg.ipj3.platform.backend.user.profile.domain.User;
import be.kdg.ipj3.platform.backend.user.api.UserId;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.UUID;

import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/users")
public class UserController {

    private final AuthenticatedUserProvider authenticatedUserProvider;
    private final UserService userService;
    private final ProfileService profileService;
    private final PublicFileManager publicFileManager;
    private final UserCosmeticApi userCosmeticApi;

    public UserController(AuthenticatedUserProvider authenticatedUserProvider, UserService userService, ProfileService profileService, PublicFileManager publicFileManager, UserCosmeticApi userCosmeticApi) {
        this.authenticatedUserProvider = authenticatedUserProvider;
        this.userService = userService;
        this.profileService = profileService;
        this.publicFileManager = publicFileManager;
        this.userCosmeticApi = userCosmeticApi;
    }

    @PostMapping("/sync")
    public ResponseEntity<Void> syncUser() {
        final UserId userId = new UserId(authenticatedUserProvider.getUserId());
        final String email = authenticatedUserProvider.getUserEmail();
        final String username = authenticatedUserProvider.getUsername();
        final String firstName = authenticatedUserProvider.getUserFirstName();
        final String lastName = authenticatedUserProvider.getUserLastName();

        userService.update(userId, email, username, firstName, lastName);

        return ResponseEntity.ok().build();
    }

    @GetMapping("/search")
    public ResponseEntity<List<UserSearchResultDto>> searchUsers(@RequestParam String query) {
        final UserId currentUserId = new UserId(authenticatedUserProvider.getUserId());

        List<UserSearchResultDto> results = userService.searchUsers(query, currentUserId)
                .stream()
                .map(user -> UserSearchResultDto.from(user, getUserAvatarFrameUrl(user.getUserId()), publicFileManager))
                .toList();

        return ResponseEntity.ok(results);
    }

    @GetMapping("/{id}")
    public ResponseEntity<UserDto> getUser(@PathVariable UUID id) {
        User user = userService.getById(new UserId(id));

        return ResponseEntity.ok(UserDto.from(user, getUserAvatarFrameUrl(user.getUserId()), publicFileManager));
    }

    @GetMapping
    public ResponseEntity<List<UserDto>> getUsersByIds(@RequestParam List<String> ids) {
        List<UserId> userIds = ids.stream()
                .map(UserId::fromString)
                .collect(Collectors.toList());

        List<UserDto> users = userService.getUsersByIds(userIds).stream()
                .map(user -> UserDto.from(user, getUserAvatarFrameUrl(user.getUserId()), publicFileManager))
                .collect(Collectors.toList());

        return ResponseEntity.ok(users);
    }

    @PostMapping("/me/avatar")
    public ResponseEntity<UserDto> updateAvatar(@RequestParam("avatar") MultipartFile file) {
        final UserId userId = new UserId(authenticatedUserProvider.getUserId());

        var user = profileService.updateAvatar(userId, file);

        return ResponseEntity.ok(UserDto.from(user, getUserAvatarFrameUrl(user.getUserId()), publicFileManager));
    }

    @PostMapping("/me/banner")
    public ResponseEntity<UserDto> updateBanner(@RequestParam("banner") MultipartFile file) {
        final UserId userId = new UserId(authenticatedUserProvider.getUserId());

        var user = profileService.updateBanner(userId, file);

        return ResponseEntity.ok(UserDto.from(user, getUserAvatarFrameUrl(user.getUserId()), publicFileManager));
    }

    @PatchMapping("/me")
    public ResponseEntity<UserDto> updateUser(@RequestBody EditUserDto editUserDto) {
        final UserId userId = new UserId(authenticatedUserProvider.getUserId());
        final NotificationPreferences notificationPreferences = new NotificationPreferences(editUserDto.inAppNotificationsEnabled(), editUserDto.emailNotificationsEnabled());

        var user = profileService.updateUser(
                userId,
                editUserDto.email(),
                editUserDto.username(),
                editUserDto.firstName(),
                editUserDto.lastName(),
                editUserDto.favouritesVisibility(),
                editUserDto.achievementsVisibility(),
                notificationPreferences
        );

        return ResponseEntity.ok(UserDto.from(user, getUserAvatarFrameUrl(user.getUserId()), publicFileManager));
    }

    private String getUserAvatarFrameUrl(UserId userId) {
        return userCosmeticApi
                .getActiveUserCosmeticOfType(userId, CosmeticTypeDto.AVATAR_FRAME)
                .map(CosmeticDto::imageUrl)
                .orElse(null);
    }

    ;
}