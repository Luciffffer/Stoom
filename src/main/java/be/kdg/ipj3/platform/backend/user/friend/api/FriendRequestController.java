package be.kdg.ipj3.platform.backend.user.friend.api;

import be.kdg.ipj3.platform.backend.common.api.security.AuthenticatedUserProvider;
import be.kdg.ipj3.platform.backend.common.domain.exception.ForbiddenException;
import be.kdg.ipj3.platform.backend.user.friend.application.FriendRequestService;
import be.kdg.ipj3.platform.backend.user.friend.application.FriendshipService;
import be.kdg.ipj3.platform.backend.user.friend.application.dtos.FriendDto;
import be.kdg.ipj3.platform.backend.user.friend.application.dtos.FriendRequestDto;
import be.kdg.ipj3.platform.backend.user.profile.domain.UserId;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/users/{userId}/friendrequests")
public class FriendRequestController {

    private final AuthenticatedUserProvider authenticatedUserProvider;
    private final FriendRequestService friendRequestService;


    public FriendRequestController(AuthenticatedUserProvider authenticatedUserProvider, FriendRequestService friendRequestService) {
        this.authenticatedUserProvider = authenticatedUserProvider;
        this.friendRequestService = friendRequestService;
    }

    @GetMapping
    public List<FriendRequestDto> getFriendRequests(@PathVariable UUID userId) {
        final UserId authenticatedUserId = new UserId(authenticatedUserProvider.getUserId());

        if (!authenticatedUserId.id().equals(userId)) {
            throw new ForbiddenException("You can only view your own friend requests");
        }

        return friendRequestService.getFriendRequests(new UserId(userId));
    }

}
