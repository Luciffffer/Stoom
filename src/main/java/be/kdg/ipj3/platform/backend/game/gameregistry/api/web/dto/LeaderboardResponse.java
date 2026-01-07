package be.kdg.ipj3.platform.backend.game.gameregistry.api.web.dto;

import be.kdg.ipj3.platform.backend.user.api.dtos.UserDto;

import java.util.List;

public record LeaderboardResponse(
        List<LeaderboardEntry> users,
        long totalCount,
        long amount,
        long offset,
        LeaderboardEntry requestedUser
) {
    public record LeaderboardEntry(
        UserDto user,
        long score,
        long rank
    ) { }
}
