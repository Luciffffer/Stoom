package be.kdg.ipj3.platform.backend.user.profile.api;

import be.kdg.ipj3.platform.backend.common.api.security.AuthenticatedUserProvider;
import be.kdg.ipj3.platform.backend.user.profile.application.UserService;
import be.kdg.ipj3.platform.backend.user.profile.domain.UserId;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/users")
public class UserController {

    private final AuthenticatedUserProvider authenticatedUserProvider;
    private final UserService userService;

    public UserController(AuthenticatedUserProvider authenticatedUserProvider, UserService userService) {
        this.authenticatedUserProvider = authenticatedUserProvider;
        this.userService = userService;
    }

    @PostMapping("/sync")
    public ResponseEntity<Void> syncUser() {
        final UserId userId = new UserId(authenticatedUserProvider.getUserId());
        final String email = authenticatedUserProvider.getUserEmail();
        final String username = authenticatedUserProvider.getUsername();

        userService.update(userId, email, username);

        return ResponseEntity.ok().build();
    }

    @GetMapping
    public ResponseEntity<List<UserDto>> getUsersByIds(@RequestParam List<String> ids) {
        List<UserId> userIds = ids.stream()
                .map(UserId::fromString)
                .collect(Collectors.toList());

        List<UserDto> users = userService.getUsersByIds(userIds).stream()
                .map(UserDto::from)
                .collect(Collectors.toList());

        return ResponseEntity.ok(users);
    }

}