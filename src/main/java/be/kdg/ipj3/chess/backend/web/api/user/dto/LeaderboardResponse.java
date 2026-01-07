package be.kdg.ipj3.chess.backend.web.api.user.dto;

import be.kdg.ipj3.chess.backend.application.user.query.LeaderboardDto;

import java.util.List;
import java.util.UUID;

public record LeaderboardResponse(
        List<UserLeaderboardDto> users,
        long offset,
        long limit,
        long totalUsers,
        UserLeaderboardDto requestingUser
) {
    public record UserLeaderboardDto(
            UUID userId,
            int score,
            long rank
    ) {
    }

    public static LeaderboardResponse fromQuery(LeaderboardDto queryLeaderboard) {
        return new LeaderboardResponse(
            queryLeaderboard.users().stream().map(user -> new UserLeaderboardDto(
                    user.userId().value(),
                    user.elo(),
                    user.rank()
            )).toList(),
            queryLeaderboard.offset(),
            queryLeaderboard.limit(),
            queryLeaderboard.totalUsers(),
            queryLeaderboard.requestingUser() != null ? new UserLeaderboardDto(
                    queryLeaderboard.requestingUser().userId().value(),
                    queryLeaderboard.requestingUser().elo(),
                    queryLeaderboard.requestingUser().rank()
            ) : null
        );
    }
}
