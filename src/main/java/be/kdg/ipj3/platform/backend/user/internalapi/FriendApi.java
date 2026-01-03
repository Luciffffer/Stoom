package be.kdg.ipj3.platform.backend.user.internalapi;

public interface FriendApi {
    boolean areFriends(UserId userAId, UserId userBId);
}
