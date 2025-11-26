package be.kdg.ipj3.platform.backend.user.friend.application;

import be.kdg.ipj3.platform.backend.user.friend.application.dtos.FriendRequestDto;
import be.kdg.ipj3.platform.backend.user.friend.domain.friendrequest.FriendRequest;
import be.kdg.ipj3.platform.backend.user.friend.domain.friendrequest.FriendRequestId;
import be.kdg.ipj3.platform.backend.user.friend.domain.friendrequest.FriendRequestRepository;
import be.kdg.ipj3.platform.backend.user.friend.domain.friendrequest.FriendRequestStatus;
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

import static org.junit.jupiter.api.Assertions.*;


@ExtendWith(MockitoExtension.class)
class FriendRequestServiceTest {

    @Mock private FriendRequestRepository friendRequestRepository;
    @Mock private UserRepository userRepository;

    @InjectMocks private FriendRequestService sut;

    private UserId requesterId;
    private UserId senderId;

    @BeforeEach
    void setup() {
        requesterId = new UserId(UUID.randomUUID());
        senderId = new UserId(UUID.randomUUID());
    }

    // region getFriendRequests

    @Test
    void getFriendRequestsShouldReturnDtosWithSenderData() {
        // Arrange
        LocalDateTime now = LocalDateTime.now();

        FriendRequest request = new FriendRequest(
                FriendRequestId.create(),
                senderId,
                requesterId,
                FriendRequestStatus.PENDING,
                now,
                null
        );

        User sender = User.create(senderId, new Email("sender@mail.com"), "senderUser");

        given(friendRequestRepository.findAllByReceiverIdAndStatus(requesterId, FriendRequestStatus.PENDING))
                .willReturn(List.of(request));

        given(userRepository.findAllByIdIn(List.of(senderId)))
                .willReturn(List.of(sender));

        // Act
        List<FriendRequestDto> result = sut.getFriendRequests(requesterId);

        // Assert
        assertThat(result).hasSize(1);
        FriendRequestDto dto = result.get(0);

        assertThat(dto.requestId()).isEqualTo(request.getId().id());
        assertThat(dto.senderId()).isEqualTo(senderId.id());
        assertThat(dto.senderUsername()).isEqualTo("senderUser");
        assertThat(dto.sentAt()).isEqualTo(now);
        assertThat(dto.status()).isEqualTo(FriendRequestStatus.PENDING);
    }

    @Test
    void getFriendRequestsShouldReturnEmptyListWhenNoneExist() {
        // Arrange
        given(friendRequestRepository.findAllByReceiverIdAndStatus(requesterId, FriendRequestStatus.PENDING))
                .willReturn(List.of());

        // Act
        List<FriendRequestDto> result = sut.getFriendRequests(requesterId);

        // Assert
        assertThat(result).isEmpty();
        verify(userRepository, never()).findAllByIdIn(any());
    }

    @Test
    void getFriendRequestsShouldSkipRequestsIfSenderNotFound() {
        // Arrange
        FriendRequest request = FriendRequest.send(senderId, requesterId);

        given(friendRequestRepository.findAllByReceiverIdAndStatus(requesterId, FriendRequestStatus.PENDING))
                .willReturn(List.of(request));

        // simulate missing sender user
        given(userRepository.findAllByIdIn(List.of(senderId)))
                .willReturn(List.of());

        // Act
        List<FriendRequestDto> result = sut.getFriendRequests(requesterId);

        // Assert
        assertThat(result).isEmpty();
        verify(userRepository).findAllByIdIn(List.of(senderId));
    }

    // endregion

    // region save

    @Test
    void saveShouldDelegateToRepository() {
        // Arrange
        FriendRequest request = mock(FriendRequest.class);

        // Act
        sut.save(request);

        // Assert
        verify(friendRequestRepository).save(request);
    }

    // endregion
}