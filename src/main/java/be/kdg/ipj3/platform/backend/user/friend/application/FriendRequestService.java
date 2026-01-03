package be.kdg.ipj3.platform.backend.user.friend.application;

import be.kdg.ipj3.platform.backend.common.domain.exception.ForbiddenException;
import be.kdg.ipj3.platform.backend.common.infrastructure.files.PublicFileManager;
import be.kdg.ipj3.platform.backend.user.friend.application.dtos.FriendRequestDto;
import be.kdg.ipj3.platform.backend.user.friend.domain.friendrequest.FriendRequest;
import be.kdg.ipj3.platform.backend.user.friend.domain.friendrequest.FriendRequestId;
import be.kdg.ipj3.platform.backend.user.friend.domain.friendrequest.FriendRequestRepository;
import be.kdg.ipj3.platform.backend.user.friend.domain.friendrequest.FriendRequestStatus;
import be.kdg.ipj3.platform.backend.user.friend.domain.friendrequest.events.FriendRequestSentEvent;
import be.kdg.ipj3.platform.backend.user.friend.domain.friendship.Friendship;
import be.kdg.ipj3.platform.backend.user.friend.domain.friendship.FriendshipRepository;
import be.kdg.ipj3.platform.backend.user.api.dtos.CosmeticDto;
import be.kdg.ipj3.platform.backend.user.api.dtos.CosmeticTypeDto;
import be.kdg.ipj3.platform.backend.user.api.UserCosmeticApi;
import be.kdg.ipj3.platform.backend.user.profile.domain.User;
import be.kdg.ipj3.platform.backend.user.api.UserId;
import be.kdg.ipj3.platform.backend.user.profile.domain.UserRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@Transactional
public class FriendRequestService {

    private final FriendRequestRepository friendRequestRepository;
    private final UserRepository userRepository;
    private final FriendshipRepository friendshipRepository;
    private final PublicFileManager publicFileManager;
    private final UserCosmeticApi userCosmeticApi;
    private final ApplicationEventPublisher eventPublisher;

    private static final Logger log = LoggerFactory.getLogger(FriendRequestService.class);

    public FriendRequestService(
            FriendRequestRepository friendRequestRepository,
            UserRepository userRepository,
            FriendshipRepository friendshipRepository,
            PublicFileManager publicFileManager,
            UserCosmeticApi userCosmeticApi,
            ApplicationEventPublisher eventPublisher
    ) {
        this.friendRequestRepository = friendRequestRepository;
        this.userRepository = userRepository;
        this.friendshipRepository = friendshipRepository;
        this.publicFileManager = publicFileManager;
        this.userCosmeticApi = userCosmeticApi;
        this.eventPublisher = eventPublisher;
    }

    /**
     * Retrieves all RECEIVED pending friend requests for the given requester (where requesterId is the receiver).
     */
    public List<FriendRequestDto> getReceivedFriendRequests(UserId requesterId) {
        List<FriendRequest> friendRequests =
                friendRequestRepository.findAllByReceiverIdAndStatus(requesterId, FriendRequestStatus.PENDING);

        // We need details of BOTH now.
        return mapToDtos(friendRequests);
    }

    /**
     * Retrieves all friend requests SENT by the given requester (where requesterId is the sender).
     */
    public List<FriendRequestDto> getSentFriendRequests(UserId requesterId) {
        List<FriendRequest> friendRequests =
                friendRequestRepository.findAllBySenderIdAndStatus(requesterId, FriendRequestStatus.PENDING);

        // We need details of BOTH parties now.
        return mapToDtos(friendRequests);
    }


    /**
     * Private helper method to fetch ALL associated user details (Sender and Receiver) and map to DTOs.
     * The context (Sent vs. Received) is handled by the initial repository call.
     * @param friendRequests The list of request entities.
     * @return List of mapped DTOs.
     */
    private List<FriendRequestDto> mapToDtos(List<FriendRequest> friendRequests) {
        if (friendRequests.isEmpty()) {
            return List.of();
        }

        // Collect ALL unique Sender IDs and Receiver IDs for a batch fetch
        List<UserId> allRequiredUserIds = friendRequests.stream()
                .flatMap(fs -> List.of(fs.getSenderPlayerId(), fs.getReceiverPlayerId()).stream())
                .distinct()
                .toList();

        // Fetch all users in a single query
        Map<UUID, User> usersById = userRepository.findAllByIdIn(allRequiredUserIds)
                .stream()
                .collect(Collectors.toMap(
                        u -> u.getUserId().id(),
                        u -> u
                ));

        // Map friendRequests to DTOs using both the Sender and Receiver objects
        return friendRequests.stream()
                .map(fs -> {
                    User sender = usersById.get(fs.getSenderPlayerId().id());
                    User receiver = usersById.get(fs.getReceiverPlayerId().id());

                    if (sender == null || receiver == null) {
                        log.warn("Sender (ID {}) or Receiver (ID {}) not found, skipping entry.",
                                fs.getSenderPlayerId().id(), fs.getReceiverPlayerId().id());
                        return null;
                    }


                    String senderAvatarFrameUrl = userCosmeticApi
                            .getActiveUserCosmeticOfType(sender.getUserId(), CosmeticTypeDto.AVATAR_FRAME)
                            .map(CosmeticDto::imageUrl)
                            .orElse(null);

                    String receiverAvatarFrameUrl = userCosmeticApi
                            .getActiveUserCosmeticOfType(receiver.getUserId(), CosmeticTypeDto.AVATAR_FRAME)
                            .map(CosmeticDto::imageUrl)
                            .orElse(null);

                    String senderAvatarUrl = publicFileManager.getPublicUrl(sender.getProfile().getAvatarPath());
                    String receiverAvatarUrl = publicFileManager.getPublicUrl(receiver.getProfile().getAvatarPath());
                    return FriendRequestDto.from(fs, sender, receiver, senderAvatarUrl, receiverAvatarUrl, senderAvatarFrameUrl, receiverAvatarFrameUrl);
                })
                .filter(Objects::nonNull)
                .toList();
    }

    /**
     * Sends a friend request from sender to receiver.
     * Validates that:
     * - The two users are not already friends
     * - There is no friend request between them (in either direction)
     *
     * @param senderId The ID of the user sending the friend request
     * @param receiverId The ID of the user receiving the friend request
     * @throws IllegalStateException if the users are already friends or a friend request already exists
     */
    public FriendRequestDto sendFriendRequest(UserId senderId, UserId receiverId){

        // Fetch sender + receiver
        User sender = userRepository.findById(new UserId(senderId.id()))
                .orElseThrow(() -> new IllegalStateException("Sender not found"));

        User receiver = userRepository.findById(new UserId(receiverId.id()))
                .orElseThrow(() -> new IllegalStateException("Receiver not found"));

        if (friendshipRepository.findByUserIds(receiverId, senderId).isPresent()){
            throw new IllegalStateException("These users are already friends");
        }

        if (friendRequestRepository.findByReceiverIdAndSenderIdAndStatus(receiverId,senderId, FriendRequestStatus.PENDING).isPresent()){
            throw new IllegalStateException("There is already a friend request between these players ");
        }

        FriendRequest friendRequest = FriendRequest.send(senderId, receiverId);
        friendRequestRepository.save(friendRequest);

        eventPublisher.publishEvent(new FriendRequestSentEvent(
                friendRequest.getId().id(),
                senderId.id(),
                sender.getUsername().username(),
                receiverId.id()
        ));

        log.info("Friend request sent between user {} and {}", senderId.id(), receiverId.id());

        String senderAvatarUrl = publicFileManager.getPublicUrl(sender.getProfile().getAvatarPath());
        String receiverAvatarUrl = publicFileManager.getPublicUrl(receiver.getProfile().getAvatarPath());
        return FriendRequestDto.from(friendRequest, sender, receiver, senderAvatarUrl, receiverAvatarUrl, "", "");

    }

    @Transactional
    public void acceptRequest(FriendRequestId requestId, UserId actingUserId) {
        FriendRequest request = friendRequestRepository.findById(requestId)
                .orElseThrow(() -> new IllegalArgumentException("Friend request not found"));

        // domain logic
        FriendRequest updated = request.accept(actingUserId);

        // store updated
        friendRequestRepository.save(updated);

        // create friendship
        Friendship friendship = Friendship.establish(
                updated.getSenderPlayerId(),
                updated.getReceiverPlayerId()
        );
        friendshipRepository.save(friendship);
    }

    @Transactional
    public void rejectRequest(FriendRequestId requestId, UserId actingUserId) {
        FriendRequest request = friendRequestRepository.findById(requestId)
                .orElseThrow(() -> new IllegalArgumentException("Friend request not found"));

        FriendRequest updated = request.reject(actingUserId);

        friendRequestRepository.save(updated);
    }

    public void save(final FriendRequest friendRequest) {
        friendRequestRepository.save(friendRequest);
    }

    @Transactional
    public void cancelRequest(FriendRequestId requestId, UserId actingUserId) {
        FriendRequest request = friendRequestRepository.findById(requestId)
                .orElseThrow(() -> new IllegalArgumentException("Friend request not found"));

        if (!request.getSenderPlayerId().equals(actingUserId)) {
            throw new ForbiddenException("You can only cancel friend requests that you sent");
        }

        FriendRequest updated = request.cancel();

        friendRequestRepository.save(updated);
    }

}