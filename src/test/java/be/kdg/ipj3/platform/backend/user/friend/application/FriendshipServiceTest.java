package be.kdg.ipj3.platform.backend.user.friend.application;

import be.kdg.ipj3.platform.backend.user.friend.application.dtos.FriendDto;
import be.kdg.ipj3.platform.backend.user.friend.domain.friendship.Friendship;
import be.kdg.ipj3.platform.backend.user.friend.domain.friendship.FriendshipId;
import be.kdg.ipj3.platform.backend.user.friend.domain.friendship.FriendshipRepository;
import be.kdg.ipj3.platform.backend.user.profile.domain.Email;
import be.kdg.ipj3.platform.backend.user.profile.domain.User;
import be.kdg.ipj3.platform.backend.user.profile.domain.UserId;
import be.kdg.ipj3.platform.backend.user.profile.domain.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class FriendshipServiceTest {

    @Mock private FriendshipRepository friendshipRepository;
    @Mock private UserRepository userRepository;

    @InjectMocks private FriendshipService sut;

    private UserId requesterId;
    private UserId friendId;

    @BeforeEach
    void setup() {
        requesterId = new UserId(UUID.randomUUID());
        friendId = new UserId(UUID.randomUUID());
    }

    // region getFriends

    @Test
    void getFriendsShouldReturnFriendDtosForRequester() {
        // Arrange
        LocalDateTime now = LocalDateTime.now();
        Friendship friendship = new Friendship(
                FriendshipId.create(),
                requesterId,
                friendId,
                now
        );

        User friend = User.create(friendId, new Email("friend@mail.com"), "friendUser", "Friend", "Foster");

        given(friendshipRepository.findAllByUserId(requesterId))
                .willReturn(List.of(friendship));

        given(userRepository.findAllByIdIn(List.of(friendId)))
                .willReturn(List.of(friend));

        // Act
        List<FriendDto> result = sut.getFriends(requesterId);

        // Assert
        assertThat(result).hasSize(1);
        FriendDto dto = result.get(0);

        assertThat(dto.userId()).isEqualTo(friendId.id());
        assertThat(dto.username()).isEqualTo("friendUser");
        assertThat(dto.since()).isEqualTo(now);
    }

    @Test
    void getFriendsShouldReturnEmptyListWhenNoFriendshipsExist() {
        // Arrange
        given(friendshipRepository.findAllByUserId(requesterId))
                .willReturn(List.of());

        // Act
        List<FriendDto> result = sut.getFriends(requesterId);

        // Assert
        assertThat(result).isEmpty();
        verify(userRepository, never()).findAllByIdIn(any());
    }

    @Test
    void getFriendsShouldSkipFriendshipsWhenUserRecordIsMissing() {
        // Arrange
        Friendship friendship = new Friendship(
                FriendshipId.create(),
                requesterId,
                friendId,
                LocalDateTime.now()
        );

        given(friendshipRepository.findAllByUserId(requesterId))
                .willReturn(List.of(friendship));

        // Simulate "friend not found"
        given(userRepository.findAllByIdIn(List.of(friendId)))
                .willReturn(List.of());

        // Act
        List<FriendDto> result = sut.getFriends(requesterId);

        // Assert
        assertThat(result).isEmpty();
        verify(userRepository).findAllByIdIn(List.of(friendId));
    }


    // endregion

    // region save

    @Test
    void saveShouldDelegateToRepository() {
        // Arrange
        Friendship friendship = mock(Friendship.class);

        // Act
        sut.save(friendship);

        // Assert
        verify(friendshipRepository).save(friendship);
    }

    // endregion
}