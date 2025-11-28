package be.kdg.ipj3.platform.backend.user.profile.api;

import be.kdg.ipj3.platform.backend.common.api.security.AuthenticatedUserProvider;
import be.kdg.ipj3.platform.backend.user.profile.application.UserService;
import be.kdg.ipj3.platform.backend.user.profile.domain.UserId;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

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
        final String firstName = authenticatedUserProvider.getUserFirstName();
        final String lastName = authenticatedUserProvider.getUserLastName();

        userService.update(userId, email, username, firstName, lastName);

        return ResponseEntity.ok().build();
    }
}