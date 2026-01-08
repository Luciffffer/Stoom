package be.kdg.ipj3.platform.backend.game.gameregistry.infrastructure.client.dto;

import java.util.List;
import java.util.UUID;

public record LeaderboardDto(
        List<UserLeaderboardDto> users,
        long offset,
        long limit,
        long totalUsers,
        UserLeaderboardDto requestingUser
) {
    public record UserLeaderboardDto(
            UUID userId,
            long score,
            long rank
    ) {
    }

}
