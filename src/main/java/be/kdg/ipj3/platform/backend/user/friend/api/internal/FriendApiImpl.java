package be.kdg.ipj3.platform.backend.user.friend.api.internal;

import be.kdg.ipj3.platform.backend.user.friend.application.FriendshipService;
import be.kdg.ipj3.platform.backend.user.internalapi.FriendApi;
import be.kdg.ipj3.platform.backend.user.internalapi.UserId;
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
