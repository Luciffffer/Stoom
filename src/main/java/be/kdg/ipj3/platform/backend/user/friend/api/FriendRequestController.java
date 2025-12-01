package be.kdg.ipj3.platform.backend.user.friend.api;

import be.kdg.ipj3.platform.backend.common.api.security.AuthenticatedUserProvider;
import be.kdg.ipj3.platform.backend.common.domain.exception.ForbiddenException;
import be.kdg.ipj3.platform.backend.user.friend.api.dtos.NewFriendRequestDto;
import be.kdg.ipj3.platform.backend.user.friend.application.FriendRequestService;
import be.kdg.ipj3.platform.backend.user.friend.application.dtos.FriendRequestDto;
import be.kdg.ipj3.platform.backend.user.profile.domain.UserId;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/friendrequests")
public class FriendRequestController {

    private final AuthenticatedUserProvider authenticatedUserProvider;
    private final FriendRequestService friendRequestService;


    public FriendRequestController(AuthenticatedUserProvider authenticatedUserProvider, FriendRequestService friendRequestService) {
        this.authenticatedUserProvider = authenticatedUserProvider;
        this.friendRequestService = friendRequestService;
    }

    @PostMapping
    public ResponseEntity<FriendRequestDto> sendFriendRequest(@RequestBody NewFriendRequestDto newFriendRequestDto) {
        final UserId authenticatedUserId = new UserId(authenticatedUserProvider.getUserId());

        FriendRequestDto dto = friendRequestService.sendFriendRequest(
                authenticatedUserId,
                new UserId(newFriendRequestDto.receiverId())
        );

        return ResponseEntity.ok(dto);
    }
}
