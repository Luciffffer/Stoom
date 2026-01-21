package be.kdg.ipj3.tictactoe.backend.domain.userstats;

import be.kdg.ipj3.tictactoe.backend.domain.UserId;

import java.util.Optional;

public interface UserStatsRepository {
    Optional<UserStats> findByUserId(UserId userId);

    void save(UserStats userStats);
}
