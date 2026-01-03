package be.kdg.ipj3.platform.backend.user.friend.api;

import be.kdg.ipj3.platform.backend.user.friend.application.FriendshipService;
import be.kdg.ipj3.platform.backend.user.api.FriendApi;
import be.kdg.ipj3.platform.backend.user.api.UserId;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true)
public class FriendApiImpl implements FriendApi {

    private final FriendshipService friendshipService;

    public FriendApiImpl(FriendshipService friendshipService) {
        this.friendshipService = friendshipService;
    }

    @Override
    public boolean areFriends(UserId userAId, UserId userBId) {
        return friendshipService.existsBetweenUsers(userAId, userBId);
    }
}
