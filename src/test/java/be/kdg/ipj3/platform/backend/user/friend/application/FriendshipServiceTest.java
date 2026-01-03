package be.kdg.ipj3.platform.backend.user.friend.application;

import be.kdg.ipj3.platform.backend.common.infrastructure.files.PublicFileManager;
import be.kdg.ipj3.platform.backend.user.friend.application.dtos.FriendDto;
import be.kdg.ipj3.platform.backend.user.friend.domain.friendship.Friendship;
import be.kdg.ipj3.platform.backend.user.friend.domain.friendship.FriendshipId;
import be.kdg.ipj3.platform.backend.user.friend.domain.friendship.FriendshipRepository;
import be.kdg.ipj3.platform.backend.user.internalapi.CosmeticTypeDto;
import be.kdg.ipj3.platform.backend.user.internalapi.UserCosmeticApi;
import be.kdg.ipj3.platform.backend.user.profile.domain.user.Email;
import be.kdg.ipj3.platform.backend.user.profile.domain.User;
import be.kdg.ipj3.platform.backend.user.profile.domain.user.Name;
import be.kdg.ipj3.platform.backend.user.internalapi.UserId;
import be.kdg.ipj3.platform.backend.user.profile.domain.UserRepository;
import be.kdg.ipj3.platform.backend.user.profile.domain.user.Username;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.*;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class FriendshipServiceTest {

    @Mock private FriendshipRepository friendshipRepository;
    @Mock private UserRepository userRepository;
    @Mock private PublicFileManager publicFileManager;
    @Mock private UserCosmeticApi userCosmeticApi;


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

        User friend = User.create(friendId, new Email("friend@mail.com"), new Username("friendUser"), new Name("Friend", "Foster"), 100);

        given(friendshipRepository.findAllByUserId(requesterId))
                .willReturn(List.of(friendship));

        given(userRepository.findAllByIdIn(List.of(friendId)))
                .willReturn(List.of(friend));
        given(userCosmeticApi.getActiveUserCosmeticOfType(any(UserId.class), eq(CosmeticTypeDto.AVATAR_FRAME)))
                .willReturn(Optional.empty());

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

    // region deleteFriendship

    @Test
    void deleteFriendshipShouldDeleteWhenActingUserIsMember() {
        // Arrange
        FriendshipId friendshipId = FriendshipId.create();
        UserId userA = requesterId;
        UserId userB = friendId;

        Friendship friendship = new Friendship(
                friendshipId,
                userA,
                userB,
                LocalDateTime.now()
        );

        given(friendshipRepository.findById(friendshipId))
                .willReturn(java.util.Optional.of(friendship));

        // Act
        sut.deleteFriendship(friendshipId, userA);

        // Assert
        verify(friendshipRepository).delete(friendship);
    }

    @Test
    void deleteFriendshipShouldThrowForbiddenWhenActingUserIsNotMember() {
        // Arrange
        FriendshipId friendshipId = FriendshipId.create();
        UserId userA = requesterId;
        UserId userB = friendId;
        UserId intruder = new UserId(UUID.randomUUID());

        Friendship friendship = new Friendship(
                friendshipId,
                userA,
                userB,
                LocalDateTime.now()
        );

        given(friendshipRepository.findById(friendshipId))
                .willReturn(java.util.Optional.of(friendship));

        // Act + Assert
        assertThatThrownBy(() -> sut.deleteFriendship(friendshipId, intruder))
                .isInstanceOf(be.kdg.ipj3.platform.backend.common.domain.exception.ForbiddenException.class)
                .hasMessageContaining("not allowed");

        verify(friendshipRepository, never()).delete(any());
    }

    @Test
    void deleteFriendshipShouldThrowWhenNotFound() {
        // Arrange
        FriendshipId friendshipId = FriendshipId.create();

        given(friendshipRepository.findById(friendshipId))
                .willReturn(java.util.Optional.empty());

        // Act + Assert
        assertThatThrownBy(() -> sut.deleteFriendship(friendshipId, requesterId))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("not found");

        verify(friendshipRepository, never()).delete(any());
    }

    // endregion
}