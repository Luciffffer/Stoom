package be.kdg.ipj3.platform.backend.user.friend.domain.friendship;

import be.kdg.ipj3.platform.backend.user.profile.domain.user.UserId;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

class FriendshipTest {

    // region Establish

    @Test
    void establishShouldCreateFriendshipWithOrderedUserIds() {
        // Arrange
        UserId smallestId = UserId.fromString("aaaaaaaa-aaaa-aaaa-aaaa-aaaaaaaaaaaa");
        UserId largestId = UserId.fromString("bbbbbbbb-bbbb-bbbb-bbbb-bbbbbbbbbbbb");

        // Act
        Friendship friendship = Friendship.establish(largestId, smallestId);

        // Assert: userAId should be the smaller UUID (b)
        assertEquals(smallestId, friendship.getUserAId());
        assertEquals(largestId, friendship.getUserBId());
        assertNotNull(friendship.getId());
        assertNotNull(friendship.getEstablishedAt());
    }

    @Test
    void establishShouldNotAllowFriendshipWithSameUser() {
        // Arrange
        UserId id = new UserId(UUID.randomUUID());

        // Act + Assert
        assertThrows(IllegalArgumentException.class,
                () -> Friendship.establish(id, id));
    }

    // endregion

    // region GetOtherUser

    @Test
    void getOtherUserShouldReturnOtherUserWhenRequesterIsUserA() {
        // Arrange
        UserId a = UserId.create();
        UserId b = UserId.create();
        Friendship friendship = new Friendship(FriendshipId.create(), a, b, LocalDateTime.now());

        // Act
        UserId other = friendship.getOtherUser(a);

        // Assert
        assertEquals(b, other);
    }

    @Test
    void getOtherUserShouldReturnOtherUserWhenRequesterIsUserB() {
        // Arrange
        UserId a = UserId.create();
        UserId b = UserId.create();
        Friendship friendship = new Friendship(FriendshipId.create(), a, b, LocalDateTime.now());

        // Act
        UserId other = friendship.getOtherUser(b);

        // Assert
        assertEquals(a, other);
    }

    @Test
    void getOtherUserShouldThrowWhenRequesterIsNotPartOfFriendship() {
        // Arrange
        UserId a = UserId.create();
        UserId b = UserId.create();
        UserId outsider = UserId.create();
        Friendship friendship = new Friendship(FriendshipId.create(), a, b, LocalDateTime.now());

        // Act + Assert
        assertThrows(IllegalArgumentException.class,
                () -> friendship.getOtherUser(outsider));
    }

    // endregion
}