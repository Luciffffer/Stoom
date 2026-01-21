package be.kdg.ipj3.chess.backend.application.user.query;

import be.kdg.ipj3.chess.backend.domain.user.UserId;

import java.net.URI;
import java.util.List;

public record LeaderboardDto(
        List<UserLeaderboardDto> users,
        long offset,
        long limit,
        long totalUsers,
        UserLeaderboardDto requestingUser
) {
    public record UserLeaderboardDto(
            UserId userId,
            String displayName,
            URI profilePictureUrl,
            int elo,
            long rank
    ) {
    }
}
