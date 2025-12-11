package be.kdg.ipj3.platform.backend.user.friend.api;

import be.kdg.ipj3.platform.backend.common.api.security.AuthenticatedUserProvider;
import be.kdg.ipj3.platform.backend.user.friend.api.dtos.NewFriendRequestDto;
import be.kdg.ipj3.platform.backend.user.friend.api.dtos.UpdateFriendRequestStatusDto;
import be.kdg.ipj3.platform.backend.user.friend.application.FriendRequestService;
import be.kdg.ipj3.platform.backend.user.friend.application.dtos.FriendRequestDto;
import be.kdg.ipj3.platform.backend.user.friend.domain.friendrequest.FriendRequestId;
import be.kdg.ipj3.platform.backend.user.profile.domain.user.UserId;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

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

    @PatchMapping("/{requestId}")
    public ResponseEntity<Void> updateStatus(
            @PathVariable UUID requestId,
            @RequestBody UpdateFriendRequestStatusDto dto
    ) {
        UserId actingUser = new UserId(authenticatedUserProvider.getUserId());

        switch (dto.status()) {
            case ACCEPTED -> friendRequestService.acceptRequest(new FriendRequestId(requestId), actingUser);
            case REJECTED -> friendRequestService.rejectRequest(new FriendRequestId(requestId), actingUser);
            default -> throw new IllegalArgumentException("Unsupported status update");
        }

        return ResponseEntity.noContent().build();
    }

    @DeleteMapping("/{friendRequestId}")
    public ResponseEntity<Void> cancelFriendRequest(@PathVariable UUID friendRequestId) {
        UserId actingUserId = new UserId(authenticatedUserProvider.getUserId());

        friendRequestService.cancelRequest(
                new FriendRequestId(friendRequestId),
                actingUserId
        );

        return ResponseEntity.noContent().build();
    }
}
