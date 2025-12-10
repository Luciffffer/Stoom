package be.kdg.ipj3.platform.backend.user.friend.api;

import be.kdg.ipj3.platform.backend.common.api.security.AuthenticatedUserProvider;
import be.kdg.ipj3.platform.backend.user.profile.domain.user.UserId;
import be.kdg.ipj3.platform.backend.user.friend.application.FriendshipService;
import be.kdg.ipj3.platform.backend.user.friend.domain.friendship.FriendshipId;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

@RestController
@RequestMapping("/api/friendships")
public class FriendshipManagementController {

    private final AuthenticatedUserProvider authenticatedUserProvider;
    private final FriendshipService friendshipService;

    public FriendshipManagementController(
            AuthenticatedUserProvider authenticatedUserProvider,
            FriendshipService friendshipService
    ) {
        this.authenticatedUserProvider = authenticatedUserProvider;
        this.friendshipService = friendshipService;
    }

    @DeleteMapping("/{friendshipId}")
    public ResponseEntity<Void> deleteFriendship(@PathVariable UUID friendshipId) {

        UserId actingUser = new UserId(authenticatedUserProvider.getUserId());

        friendshipService.deleteFriendship(
                new FriendshipId(friendshipId),
                actingUser
        );

        return ResponseEntity.noContent().build();
    }
}