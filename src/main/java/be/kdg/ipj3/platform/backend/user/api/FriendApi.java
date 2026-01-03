package be.kdg.ipj3.platform.backend.user.api;

public interface FriendApi {
    boolean areFriends(UserId userAId, UserId userBId);
}
