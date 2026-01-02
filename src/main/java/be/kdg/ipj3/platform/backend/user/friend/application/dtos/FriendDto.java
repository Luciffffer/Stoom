package be.kdg.ipj3.platform.backend.user.friend.application.dtos;

import be.kdg.ipj3.platform.backend.user.friend.domain.friendship.Friendship;
import be.kdg.ipj3.platform.backend.user.profile.domain.User;

import java.time.LocalDateTime;
import java.util.UUID;

/**
 * Data Transfer Object used to combine friendship and user information
 * for representing a friend in the context of a friendship.
 */
public record FriendDto(
        UUID friendshipId,

        UUID userId,
        String username,
        String avatarUrl,
        String avatarFrameUrl,
        LocalDateTime since
) {
    public static FriendDto from(Friendship fs, User friend, String avatarUrl, String avatarFrameUrl) {
        return new FriendDto(
                fs.getId().id(),
                friend.getUserId().id(),
                friend.getUsername().username(),
                avatarUrl,
                avatarFrameUrl,
                fs.getEstablishedAt()
        );
    }
}
