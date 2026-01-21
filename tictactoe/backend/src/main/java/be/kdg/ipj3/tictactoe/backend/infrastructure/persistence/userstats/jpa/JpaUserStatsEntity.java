package be.kdg.ipj3.tictactoe.backend.infrastructure.persistence.userstats.jpa;

import be.kdg.ipj3.tictactoe.backend.domain.UserId;
import be.kdg.ipj3.tictactoe.backend.domain.userstats.UserStats;
import jakarta.persistence.*;

import java.util.UUID;

@Entity
@Table(name = "user_stats")
public class JpaUserStatsEntity {
    @Id
    private UUID userId;

    @Column(nullable = false)
    private int gamesPlayed;

    @Column(nullable = false)
    private int wins;

    @Column(nullable = false)
    private int draws;

    protected JpaUserStatsEntity() { } // for JPA

    public JpaUserStatsEntity(UUID userId, int gamesPlayed, int wins, int draws) {
        this.userId = userId;
        this.gamesPlayed = gamesPlayed;
        this.wins = wins;
        this.draws = draws;
    }

    public static JpaUserStatsEntity fromDomain(UserStats userStats) {
        return new JpaUserStatsEntity(
                userStats.getUserId().id(),
                userStats.getGamesPlayed(),
                userStats.getWins(),
                userStats.getDraws());
    }

    public static UserStats toDomain(JpaUserStatsEntity entity) {
        return new UserStats(
                new UserId(entity.userId),
                entity.gamesPlayed,
                entity.wins,
                entity.draws);
    }
}
