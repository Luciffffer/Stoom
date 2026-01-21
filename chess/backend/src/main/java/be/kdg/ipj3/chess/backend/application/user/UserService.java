package be.kdg.ipj3.chess.backend.application.user;

import be.kdg.ipj3.chess.backend.application.user.query.LeaderboardDto;
import be.kdg.ipj3.chess.backend.domain.exception.NotFoundException;
import be.kdg.ipj3.chess.backend.domain.user.User;
import be.kdg.ipj3.chess.backend.domain.user.UserId;
import be.kdg.ipj3.chess.backend.domain.user.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.net.URI;
import java.util.List;

@Service
@Transactional
public class UserService {

    private final UserRepository users;

    public UserService(UserRepository users) {
        this.users = users;
    }

    public User createOrUpdateUser(
            UserId userId,
            String displayName,
            URI profilePictureUrl
    ) {
        var user = users.findById(userId);

        if (user.isPresent()) {
            var existingUser = user.get();
            existingUser.updateData(displayName, profilePictureUrl);
            users.save(existingUser);
            return existingUser;
        } else {
            var newUser = new User(
                    userId,
                    displayName,
                    profilePictureUrl
            );
            users.save(newUser);
            return newUser;
        }
    }

    public LeaderboardDto getLeaderboard(
            long limit,
            long offset,
            UserId requestingUserId
    ) {
        var leaderboardUsers = users.findTopByEloDesc(limit, offset);
        var totalUsers = users.count();

        User requestingUser = null;
        long requestingUserRank = -1;
        if (requestingUserId != null) {
            requestingUser = users.findById(requestingUserId).orElse(null);
            if (requestingUser != null) {
                requestingUserRank = users.findRank(requestingUserId);
            }
        }

        return new LeaderboardDto(
                leaderboardUsers.stream()
                        .map(user -> new LeaderboardDto.UserLeaderboardDto(
                                user.getId(),
                                user.getDisplayName(),
                                user.getProfilePictureUrl(),
                                user.getElo(),
                                // Determine rank based on offset
                                offset + leaderboardUsers.indexOf(user) + 1
                        ))
                        .toList(),
                offset,
                limit,
                totalUsers,
                requestingUser != null
                        ? new LeaderboardDto.UserLeaderboardDto(
                                requestingUser.getId(),
                                requestingUser.getDisplayName(),
                                requestingUser.getProfilePictureUrl(),
                                requestingUser.getElo(),
                                requestingUserRank
                        )
                        : null
        );
    }

}
