package be.kdg.ipj3.platform.backend.user.friend.application;

import be.kdg.ipj3.platform.backend.common.domain.exception.ForbiddenException;
import be.kdg.ipj3.platform.backend.common.infrastructure.files.PublicFileManager;
import be.kdg.ipj3.platform.backend.user.friend.application.dtos.FriendDto;
import be.kdg.ipj3.platform.backend.user.friend.domain.friendship.Friendship;
import be.kdg.ipj3.platform.backend.user.friend.domain.friendship.FriendshipId;
import be.kdg.ipj3.platform.backend.user.friend.domain.friendship.FriendshipRepository;
import be.kdg.ipj3.platform.backend.user.internalapi.CosmeticDto;
import be.kdg.ipj3.platform.backend.user.internalapi.CosmeticTypeDto;
import be.kdg.ipj3.platform.backend.user.internalapi.UserCosmeticApi;
import be.kdg.ipj3.platform.backend.user.profile.domain.User;
import be.kdg.ipj3.platform.backend.user.internalapi.UserId;
import be.kdg.ipj3.platform.backend.user.profile.domain.UserRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Map;
import java.util.Objects;
import java.util.UUID;


import java.util.List;
import java.util.stream.Collectors;

@Service
@Transactional
public class FriendshipService {

    private final FriendshipRepository friendshipRepository;
    private final UserRepository userRepository;
    private final PublicFileManager publicFileManager;
    private final UserCosmeticApi userCosmeticApi;


    private static final Logger log = LoggerFactory.getLogger(FriendshipService.class);

    public FriendshipService(FriendshipRepository friendshipRepository, UserRepository userRepository, PublicFileManager publicFileManager, UserCosmeticApi userCosmeticApi) {
        this.friendshipRepository = friendshipRepository;
        this.userRepository = userRepository;
        this.publicFileManager = publicFileManager;
        this.userCosmeticApi = userCosmeticApi;
    }

    /**
     * Retrieves a list of friends for the given requester.
     *
     * @param requesterId The ID of the user requesting their friends list.
     * @return A list of FriendDto representing the user's friends.
     */
    public List<FriendDto> getFriends(UserId requesterId) {

        List<Friendship> friendships =
                friendshipRepository.findAllByUserId(requesterId);

        // Extract friend IDs from friendships
        List<UserId> friendIds = friendships.stream()
                .map(fs -> fs.getOtherUser(requesterId))
                .toList();

        // If no friends, return empty list
        if (friendIds.isEmpty()) {
            return List.of();
        }

        // Fetch all friend users in a single query
        Map<UUID, User> usersById = userRepository.findAllByIdIn(friendIds)
                .stream()
                .collect(Collectors.toMap(
                        u -> u.getUserId().id(),
                        u -> u
                ));

        // Map friendships to FriendDto using the fetched users
        return friendships.stream()
                .map(fs -> {
                    UserId fid = fs.getOtherUser(requesterId);
                    User friend = usersById.get(fid.id());
                    if (friend == null) {
                        log.warn("User with ID {} not found, skipping entry.", fid.id());
                        return null;
                    }

                    String friendAvatarFrameUrl = userCosmeticApi
                            .getActiveUserCosmeticOfType(friend.getUserId(), CosmeticTypeDto.AVATAR_FRAME)
                            .map(CosmeticDto::imageUrl)
                            .orElse(null);

                    String friendAvatarUrl = publicFileManager.getPublicUrl(friend.getProfile().getAvatarPath());

                    return FriendDto.from(fs, friend, friendAvatarUrl, friendAvatarFrameUrl);
                })
                .filter(Objects::nonNull)
                .toList();
    }

    @Transactional
    public void deleteFriendship(FriendshipId friendshipId, UserId actingUserId) {
        // Get freiendship
        Friendship friendship = friendshipRepository.findById(friendshipId)
                .orElseThrow(() -> new IllegalArgumentException("Friendship not found"));

        // Check if user is part of teh friendship
        boolean isMember = friendship.getUserAId().equals(actingUserId)
                || friendship.getUserBId().equals(actingUserId);

        if (!isMember) {
            throw new ForbiddenException("You are not allowed to delete this friendship");
        }

        // Delete friendship
        friendshipRepository.delete(friendship);
    }

    public boolean existsBetweenUsers(UserId userAId, UserId userBId) {
        Friendship friendship = friendshipRepository.findFriendshipBetweenUsers(userAId, userBId)
                .orElse(null);
        return friendship != null;
    }

    public void save(final Friendship friendship) {
        friendshipRepository.save(friendship);
    }
}