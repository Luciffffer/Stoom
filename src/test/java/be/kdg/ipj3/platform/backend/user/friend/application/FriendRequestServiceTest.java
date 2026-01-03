package be.kdg.ipj3.platform.backend.user.friend.application;

import be.kdg.ipj3.platform.backend.common.domain.exception.ForbiddenException;
import be.kdg.ipj3.platform.backend.common.infrastructure.files.PublicFileManager;
import be.kdg.ipj3.platform.backend.user.friend.application.dtos.FriendRequestDto;
import be.kdg.ipj3.platform.backend.user.friend.domain.friendrequest.FriendRequest;
import be.kdg.ipj3.platform.backend.user.friend.domain.friendrequest.FriendRequestId;
import be.kdg.ipj3.platform.backend.user.friend.domain.friendrequest.FriendRequestRepository;
import be.kdg.ipj3.platform.backend.user.friend.domain.friendrequest.FriendRequestStatus;
import be.kdg.ipj3.platform.backend.user.friend.domain.friendship.Friendship;
import be.kdg.ipj3.platform.backend.user.friend.domain.friendship.FriendshipRepository;
import be.kdg.ipj3.platform.backend.user.api.dtos.CosmeticTypeDto;
import be.kdg.ipj3.platform.backend.user.api.UserCosmeticApi;
import be.kdg.ipj3.platform.backend.user.profile.domain.user.Email;
import be.kdg.ipj3.platform.backend.user.profile.domain.User;
import be.kdg.ipj3.platform.backend.user.profile.domain.user.Name;
import be.kdg.ipj3.platform.backend.user.api.UserId;
import be.kdg.ipj3.platform.backend.user.profile.domain.UserRepository;
import be.kdg.ipj3.platform.backend.user.profile.domain.user.Username;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.context.ApplicationEventPublisher;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.*;
import static org.junit.jupiter.api.Assertions.*;


@ExtendWith(MockitoExtension.class)
class FriendRequestServiceTest {

    @Mock private FriendRequestRepository friendRequestRepository;
    @Mock private UserRepository userRepository;
    @Mock private FriendshipRepository friendshipRepository;
    @Mock private PublicFileManager publicFileManager;
    @Mock private UserCosmeticApi userCosmeticApi;
    @Mock private ApplicationEventPublisher eventPublisher;

    @InjectMocks private FriendRequestService sut;

    private UserId aliceId; // The current requester (Receiver for incoming, Sender for outgoing)
    private UserId bobId;
    private UserId charlieId;
    private UserId kwikId;
    private UserId kwakId;
    private UserId kwekId;

    private User alice;
    private User bob;
    private User charlie;
    private User kwik;
    private User kwak;
    private User kwek;

    @BeforeEach
    void setup() {
        aliceId = new UserId(UUID.randomUUID());
        bobId = new UserId(UUID.randomUUID());
        charlieId = new UserId(UUID.randomUUID());
        kwikId = new UserId(UUID.randomUUID());
        kwakId = new UserId(UUID.randomUUID());
        kwekId = new UserId(UUID.randomUUID());


        alice = User.create(aliceId, new Email("alice@mail.com"), new Username("AliceUser"), new Name("Alice", "Anderson"), 100);
        bob = User.create(bobId, new Email("bob@mail.com"), new Username("BobUser"), new Name("Bob", "Brown"), 100);
        charlie = User.create(charlieId, new Email("charlie@mail.com"), new Username("CharlieUser"), new Name("Charlie", "Clark"), 100);
        kwik = User.create(kwikId, new Email("kwik@gmail.com"), new Username("Kwik"), new Name("KwikUser", "duck"), 100);
        kwak = User.create(kwakId, new Email("kwak@gmail.com"), new Username("Kwak"), new Name("KwakUser", "duck"), 100);
        kwek = User.create(kwekId, new Email("kwek@gmail.com"), new Username("Kwek"), new Name("KwekUser", "duck"), 100);
    }

    // region getReceivedFriendRequests

    @Test
    void getReceivedFriendRequestsShouldReturnDtosWithFullSenderAndReceiverData() {
        // Arrange
        LocalDateTime now = LocalDateTime.now();

        // Bob (Sender) sends to Alice (Receiver/Requester)
        FriendRequest request = new FriendRequest(
                FriendRequestId.create(),
                bobId, // Sender: Bob
                aliceId, // Receiver: Alice
                FriendRequestStatus.PENDING,
                now,
                null
        );

        // Repository call: Alice (Receiver) looks for pending requests
        given(friendRequestRepository.findAllByReceiverIdAndStatus(aliceId, FriendRequestStatus.PENDING))
                .willReturn(List.of(request));

        // User fetch: We need details for BOTH Bob (Sender) and Alice (Receiver)
        given(userRepository.findAllByIdIn(List.of(bobId, aliceId)))
                .willReturn(List.of(bob, alice));
        given(userCosmeticApi.getActiveUserCosmeticOfType(any(UserId.class), eq(CosmeticTypeDto.AVATAR_FRAME)))
                .willReturn(Optional.empty());

        // Act
        List<FriendRequestDto> result = sut.getReceivedFriendRequests(aliceId);

        // Assert
        assertThat(result).hasSize(1);
        FriendRequestDto dto = result.get(0);

        // Verify DTO contains full, correct data
        assertThat(dto.requestId()).isEqualTo(request.getId().id());
        assertThat(dto.sentAt()).isEqualTo(now);
        assertThat(dto.status()).isEqualTo(FriendRequestStatus.PENDING);

        // Assert SENDER data (Bob)
        assertThat(dto.senderId()).isEqualTo(bobId.id());
        assertThat(dto.senderUsername()).isEqualTo("BobUser");

        // Assert RECEIVER data (Alice)
        assertThat(dto.receiverId()).isEqualTo(aliceId.id());
        assertThat(dto.receiverUsername()).isEqualTo("AliceUser");
    }

    @Test
    void getReceivedFriendRequestsShouldReturnEmptyListWhenNoneExist() {
        // Arrange
        given(friendRequestRepository.findAllByReceiverIdAndStatus(aliceId, FriendRequestStatus.PENDING))
                .willReturn(List.of());

        // Act
        List<FriendRequestDto> result = sut.getReceivedFriendRequests(aliceId);

        // Assert
        assertThat(result).isEmpty();
        // Should not try to fetch any users
        verify(userRepository, never()).findAllByIdIn(any());
    }

    @Test
    void getReceivedFriendRequestsShouldSkipRequestsIfSenderOrReceiverNotFound() {
        // Arrange
        FriendRequest request1 = FriendRequest.send(bobId, aliceId); // Alice is Receiver, Bob is Sender
        FriendRequest request2 = FriendRequest.send(charlieId, aliceId); // Alice is Receiver, Charlie is Sender (Charlie will be missing)

        given(friendRequestRepository.findAllByReceiverIdAndStatus(aliceId, FriendRequestStatus.PENDING))
                .willReturn(List.of(request1, request2));

        // Simulate Charlie missing from the user fetch result
        given(userRepository.findAllByIdIn(anyList()))
                .willReturn(List.of(bob, alice));
        given(userCosmeticApi.getActiveUserCosmeticOfType(any(UserId.class), eq(CosmeticTypeDto.AVATAR_FRAME)))
                .willReturn(Optional.empty());

        // Act
        List<FriendRequestDto> result = sut.getReceivedFriendRequests(aliceId);

        // Assert
        // Only request1 (Bob -> Alice) should remain
        assertThat(result).hasSize(1);
        assertThat(result.get(0).senderUsername()).isEqualTo("BobUser");
    }


    // endregion

    // region getSentFriendRequests

    @Test
    void getSentFriendRequestsShouldReturnDtosWithFullSenderAndReceiverData() {
        // Arrange
        LocalDateTime now = LocalDateTime.now();

        // Alice (Sender/Requester) sends to Bob (Receiver)
        FriendRequest request1 = new FriendRequest(
                FriendRequestId.create(),
                aliceId, // Sender
                bobId, // Receiver
                FriendRequestStatus.PENDING,
                now,
                null
        );

        // Alice (Sender) sends to Charlie (Receiver)
        FriendRequest request2 = new FriendRequest(
                FriendRequestId.create(),
                aliceId, // Sender
                charlieId, // Receiver
                FriendRequestStatus.PENDING,
                now.minusDays(1),
                null
        );

        given(friendRequestRepository.findAllBySenderIdAndStatus(aliceId, FriendRequestStatus.PENDING))
                .willReturn(List.of(request1, request2));

        given(userRepository.findAllByIdIn(List.of(aliceId, bobId, charlieId)))
                .willReturn(List.of(alice, bob, charlie));
        given(userCosmeticApi.getActiveUserCosmeticOfType(any(UserId.class), eq(CosmeticTypeDto.AVATAR_FRAME)))
                .willReturn(Optional.empty());

        // Act
        List<FriendRequestDto> result = sut.getSentFriendRequests(aliceId);

        // Assert
        assertThat(result).hasSize(2);

        // Assert DTO 1 (Sent to Bob)
        FriendRequestDto dto1 = result.stream().filter(d -> d.receiverUsername().equals("BobUser")).findFirst().get();
        assertThat(dto1.requestId()).isEqualTo(request1.getId().id());

        // Assert SENDER data (Alice)
        assertThat(dto1.senderId()).isEqualTo(aliceId.id());
        assertThat(dto1.senderUsername()).isEqualTo("AliceUser");

        // Assert RECEIVER data (Bob)
        assertThat(dto1.receiverId()).isEqualTo(bobId.id());
        assertThat(dto1.receiverUsername()).isEqualTo("BobUser");

        // Assert DTO 2 (Sent to Charlie)
        FriendRequestDto dto2 = result.stream().filter(d -> d.receiverUsername().equals("CharlieUser")).findFirst().get();

        // Assert SENDER data (Alice)
        assertThat(dto2.senderId()).isEqualTo(aliceId.id());
        assertThat(dto2.senderUsername()).isEqualTo("AliceUser");

        // Assert RECEIVER data (Charlie)
        assertThat(dto2.receiverId()).isEqualTo(charlieId.id());
        assertThat(dto2.receiverUsername()).isEqualTo("CharlieUser");
    }

    @Test
    void getSentFriendRequestsShouldReturnEmptyListWhenNoneExist() {
        // Arrange
        given(friendRequestRepository.findAllBySenderIdAndStatus(aliceId, FriendRequestStatus.PENDING))
                .willReturn(List.of());

        // Act
        List<FriendRequestDto> result = sut.getSentFriendRequests(aliceId);

        // Assert
        assertThat(result).isEmpty();
        verify(userRepository, never()).findAllByIdIn(any());
    }

    @Test
    void getSentFriendRequestsShouldSkipRequestsIfSenderOrReceiverNotFound() {
        // Arrange
        FriendRequest request1 = FriendRequest.send(aliceId, bobId); // Alice is Sender, Bob is Receiver (All good)
        FriendRequest request2 = FriendRequest.send(aliceId, charlieId); // Alice is Sender, Charlie is Receiver (Charlie will be missing)

        given(friendRequestRepository.findAllBySenderIdAndStatus(aliceId, FriendRequestStatus.PENDING))
                .willReturn(List.of(request1, request2));

        // Simulate Charlie missing from the user fetch result
        given(userRepository.findAllByIdIn(List.of(aliceId, bobId, charlieId)))
                .willReturn(List.of(alice, bob)); // Only Alice and Bob are returned
        given(userCosmeticApi.getActiveUserCosmeticOfType(any(UserId.class), eq(CosmeticTypeDto.AVATAR_FRAME)))
                .willReturn(Optional.empty());

        // Act
        List<FriendRequestDto> result = sut.getSentFriendRequests(aliceId);

        // Assert
        // Only request1 (Alice -> Bob) should remain
        assertThat(result).hasSize(1);
        assertThat(result.get(0).receiverUsername()).isEqualTo("BobUser");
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

    // region sendFriendRequest

    @Test
    void sendFriendRequestShouldCreateAndReturnDto() {
        // Arrange
        given(userRepository.findById(aliceId)).willReturn(Optional.of(alice));
        given(userRepository.findById(bobId)).willReturn(Optional.of(bob));

        // No existing friendship
        given(friendshipRepository.findByUserIds(bobId, aliceId)).willReturn(Optional.empty());

        // No existing friend request in either direction
        given(friendRequestRepository.findByReceiverIdAndSenderIdAndStatus(bobId, aliceId, FriendRequestStatus.PENDING)).willReturn(Optional.empty());

        ArgumentCaptor<FriendRequest> captor = ArgumentCaptor.forClass(FriendRequest.class);

        // Act
        FriendRequestDto dto = sut.sendFriendRequest(aliceId, bobId);

        // Assert
        verify(friendRequestRepository).save(captor.capture());
        FriendRequest saved = captor.getValue();

        assertThat(saved.getSenderPlayerId()).isEqualTo(aliceId);
        assertThat(saved.getReceiverPlayerId()).isEqualTo(bobId);

        assertThat(dto.senderId()).isEqualTo(aliceId.id());
        assertThat(dto.receiverId()).isEqualTo(bobId.id());
    }

    @Test
    void sendFriendRequestShouldThrowWhenSenderNotFound() {
        // Arrange
        given(userRepository.findById(aliceId)).willReturn(Optional.empty());

        // Act + Assert
        IllegalStateException ex = assertThrows(
                IllegalStateException.class,
                () -> sut.sendFriendRequest(aliceId, bobId)
        );

        assertThat(ex.getMessage()).contains("Sender not found");
    }

    @Test
    void sendFriendRequestShouldThrowWhenReceiverNotFound() {
        // Arrange
        given(userRepository.findById(aliceId)).willReturn(Optional.of(alice));
        given(userRepository.findById(bobId)).willReturn(Optional.empty());

        // Act + Assert
        IllegalStateException ex = assertThrows(
                IllegalStateException.class,
                () -> sut.sendFriendRequest(aliceId, bobId)
        );

        assertThat(ex.getMessage()).contains("Receiver not found");
    }

    @Test
    void sendFriendRequestShouldThrowWhenUsersAreAlreadyFriends() {
        // Arrange
        given(userRepository.findById(aliceId)).willReturn(Optional.of(alice));
        given(userRepository.findById(bobId)).willReturn(Optional.of(bob));

        given(friendshipRepository.findByUserIds(bobId, aliceId))
                .willReturn(Optional.of(mock(Friendship.class)));

        // Act + Assert
        IllegalStateException ex = assertThrows(
                IllegalStateException.class,
                () -> sut.sendFriendRequest(aliceId, bobId)
        );

        assertThat(ex.getMessage()).contains("already friends");
    }

    @Test
    void sendFriendRequestShouldThrowWhenFriendRequestAlreadyExists() {
        // Arrange
        given(userRepository.findById(aliceId)).willReturn(Optional.of(alice));
        given(userRepository.findById(bobId)).willReturn(Optional.of(bob));

        given(friendshipRepository.findByUserIds(bobId, aliceId))
                .willReturn(Optional.empty());

        given(friendRequestRepository.findByReceiverIdAndSenderIdAndStatus(
                bobId,
                aliceId,
                FriendRequestStatus.PENDING
        )).willReturn(Optional.of(new FriendRequest(FriendRequestId.create(), aliceId, bobId, FriendRequestStatus.PENDING, LocalDateTime.now(), null)));


        // Act + Assert
        IllegalStateException ex = assertThrows(
                IllegalStateException.class,
                () -> sut.sendFriendRequest(aliceId, bobId)
        );

    }

    @Test
    void acceptRequestShouldAcceptPendingRequestAndCreateFriendship() {
        // Arrange
        FriendRequestId requestId = FriendRequestId.create();

        FriendRequest pending = mock(FriendRequest.class);

        given(friendRequestRepository.findById(requestId))
                .willReturn(Optional.of(pending));

        // After calling domain logic (request.accept), a NEW updated instance must be returned
        FriendRequest updated = mock(FriendRequest.class);
        given(pending.accept(bobId)).willReturn(updated);

        // Sender / receiver for friendship
        given(updated.getSenderPlayerId()).willReturn(aliceId);
        given(updated.getReceiverPlayerId()).willReturn(bobId);

        // Act
        sut.acceptRequest(requestId, bobId);

        // Assert
        verify(friendRequestRepository).save(updated);

        // Friendship created
        verify(friendshipRepository).save(any(Friendship.class));
    }

    @Test
    void acceptRequestShouldThrowWhenRequestNotFound() {
        // Arrange
        FriendRequestId requestId = FriendRequestId.create();
        given(friendRequestRepository.findById(requestId)).willReturn(Optional.empty());

        // Act + Assert
        IllegalArgumentException ex = assertThrows(
                IllegalArgumentException.class,
                () -> sut.acceptRequest(requestId, bobId)
        );

        assertThat(ex.getMessage()).contains("not found");
    }

    @Test
    void acceptRequestShouldThrowWhenDomainRejectsActingUser() {
        // Arrange
        FriendRequestId requestId = FriendRequestId.create();
        FriendRequest pending = mock(FriendRequest.class);

        given(friendRequestRepository.findById(requestId))
                .willReturn(Optional.of(pending));

        // Domain model enforces "only receiver may accept", so simulate that
        given(pending.accept(aliceId))
                .willThrow(new IllegalArgumentException("Only the receiver can accept"));

        // Act + Assert
        IllegalArgumentException ex = assertThrows(
                IllegalArgumentException.class,
                () -> sut.acceptRequest(requestId, aliceId)
        );

        assertThat(ex.getMessage()).contains("Only the receiver");
        verify(friendshipRepository, never()).save(any());
        verify(friendRequestRepository, never()).save(any());
    }

    @Test
    void rejectRequestShouldRejectPendingRequest() {
        // Arrange
        FriendRequestId requestId = FriendRequestId.create();

        FriendRequest pending = mock(FriendRequest.class);
        FriendRequest updated = mock(FriendRequest.class);

        given(friendRequestRepository.findById(requestId))
                .willReturn(Optional.of(pending));

        given(pending.reject(bobId)).willReturn(updated);

        // Act
        sut.rejectRequest(requestId, bobId);

        // Assert
        verify(friendRequestRepository).save(updated);

        // No friendship should be created
        verify(friendshipRepository, never()).save(any());
    }

    @Test
    void rejectRequestShouldThrowWhenRequestNotFound() {
        // Arrange
        FriendRequestId requestId = FriendRequestId.create();

        given(friendRequestRepository.findById(requestId))
                .willReturn(Optional.empty());

        // Act + Assert
        IllegalArgumentException ex = assertThrows(
                IllegalArgumentException.class,
                () -> sut.rejectRequest(requestId, bobId)
        );

        assertThat(ex.getMessage()).contains("not found");
    }

    @Test
    void rejectRequestShouldThrowWhenDomainRejectsActingUser() {
        // Arrange
        FriendRequestId requestId = FriendRequestId.create();
        FriendRequest pending = mock(FriendRequest.class);

        given(friendRequestRepository.findById(requestId))
                .willReturn(Optional.of(pending));

        // Domain logic says: only receiver can reject
        given(pending.reject(aliceId))
                .willThrow(new IllegalArgumentException("Only the receiver can reject"));

        // Act + Assert
        IllegalArgumentException ex = assertThrows(
                IllegalArgumentException.class,
                () -> sut.rejectRequest(requestId, aliceId)
        );

        assertThat(ex.getMessage()).contains("Only the receiver");
        verify(friendRequestRepository, never()).save(any());
    }

// endregion


    // region cancelRequest

    @Test
    void cancelRequestShouldSetStatusToRevokedWhenSenderCancels() {
        // Arrange
        UserId sender = aliceId;
        UserId receiver = bobId;

        FriendRequest original = FriendRequest.send(sender, receiver);

        given(friendRequestRepository.findById(original.getId()))
                .willReturn(Optional.of(original));

        // capture save()
        ArgumentCaptor<FriendRequest> captor = ArgumentCaptor.forClass(FriendRequest.class);

        // Act
        sut.cancelRequest(original.getId(), sender);

        // Assert
        verify(friendRequestRepository).save(captor.capture());

        FriendRequest saved = captor.getValue();

        assertThat(saved.getStatus()).isEqualTo(FriendRequestStatus.REVOKED);
        assertThat(saved.getRespondedAt()).isNotNull();
    }

    @Test
    void cancelRequestShouldThrowWhenActingUserIsNotSender() {
        // Arrange
        UserId sender = aliceId;
        UserId receiver = bobId;

        FriendRequest original = FriendRequest.send(sender, receiver);

        given(friendRequestRepository.findById(original.getId()))
                .willReturn(Optional.of(original));

        // Act + Assert
        assertThatThrownBy(() ->
                sut.cancelRequest(original.getId(), receiver) // receiver tries to cancel
        )
                .isInstanceOf(ForbiddenException.class)
                .hasMessageContaining("only cancel friend requests that you sent");

        verify(friendRequestRepository, never()).save(any());
    }

    @Test
    void cancelRequestShouldThrowWhenNotPending() {
        // Arrange
        UserId sender = aliceId;
        UserId receiver = bobId;

        FriendRequest request = FriendRequest.send(sender, receiver);
        request = request.accept(receiver); // NOT pending

        given(friendRequestRepository.findById(request.getId()))
                .willReturn(Optional.of(request));

        // Act + Assert
        FriendRequest finalRequest = request;
        assertThatThrownBy(() ->
                sut.cancelRequest(finalRequest.getId(), sender)
        )
                .isInstanceOf(IllegalStateException.class);

        verify(friendRequestRepository, never()).save(any());
    }

// endregion




}