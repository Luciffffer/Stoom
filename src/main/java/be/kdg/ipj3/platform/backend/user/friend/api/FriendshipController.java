package be.kdg.ipj3.platform.backend.user.friend.api;

import be.kdg.ipj3.platform.backend.user.friend.application.dtos.FriendDto;
import be.kdg.ipj3.platform.backend.user.friend.application.FriendshipService;
import be.kdg.ipj3.platform.backend.user.profile.domain.user.UserId;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/users/{userId}/friends")
public class FriendshipController {

    private final FriendshipService friendshipService;

    public FriendshipController(FriendshipService friendshipService) {
        this.friendshipService = friendshipService;
    }

    @GetMapping
    public List<FriendDto> getFriends(@PathVariable UUID userId) {
        return friendshipService.getFriends(new UserId(userId));
    }
}
