package be.kdg.ipj3.platform.backend.user.friend.application;

import be.kdg.ipj3.platform.backend.user.friend.application.dtos.FriendDto;
import be.kdg.ipj3.platform.backend.user.friend.application.dtos.FriendRequestDto;
import be.kdg.ipj3.platform.backend.user.friend.domain.friendrequest.FriendRequest;
import be.kdg.ipj3.platform.backend.user.friend.domain.friendrequest.FriendRequestRepository;
import be.kdg.ipj3.platform.backend.user.friend.domain.friendrequest.FriendRequestStatus;
import be.kdg.ipj3.platform.backend.user.friend.domain.friendship.Friendship;
import be.kdg.ipj3.platform.backend.user.friend.domain.friendship.FriendshipRepository;
import be.kdg.ipj3.platform.backend.user.profile.api.UserController;
import be.kdg.ipj3.platform.backend.user.profile.domain.User;
import be.kdg.ipj3.platform.backend.user.profile.domain.UserId;
import be.kdg.ipj3.platform.backend.user.profile.domain.UserRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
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

    private static final Logger log = LoggerFactory.getLogger(FriendRequestService.class);

    public FriendRequestService(FriendRequestRepository friendRequestRepository, UserRepository userRepository) {
        this.friendRequestRepository = friendRequestRepository;
        this.userRepository = userRepository;
    }


    /**
     * Retrieves all INCOMING pending friend requests for the given requester.
     * @param requesterId
     * @return
     */
    public List<FriendRequestDto> getFriendRequests(UserId requesterId) {

        List<FriendRequest> friendRequests =
                friendRequestRepository.findAllByReceiverIdAndStatus(requesterId, FriendRequestStatus.PENDING);

        // If no requests, return empty list
        if (friendRequests.isEmpty()) {
            return List.of();
        }

        // Extract sender IDs from friend requests
        List<UserId> senderIds = friendRequests.stream()
                .map(fs -> fs.getSenderPlayerId())
                .toList();

        // Fetch all senders in a single query
        Map<UUID, User> usersById = userRepository.findAllByIdIn(senderIds)
                .stream()
                .collect(Collectors.toMap(
                        u -> u.getUserId().id(),
                        u -> u
                ));

        // Map friendRequests to FriendRequest using the fetched users
        return friendRequests.stream()
                .map(fs -> {
                    UserId fid = fs.getSenderPlayerId();
                    User sender = usersById.get(fid.id());
                    if (sender == null) {
                        log.warn("User with ID {} not found, skipping entry.", fid.id());
                        return null;
                    }
                    return FriendRequestDto.from(fs, sender);
                })
                .filter(Objects::nonNull)
                .toList();
    }

    public void save(final FriendRequest friendRequest) {
        friendRequestRepository.save(friendRequest);
    }
}