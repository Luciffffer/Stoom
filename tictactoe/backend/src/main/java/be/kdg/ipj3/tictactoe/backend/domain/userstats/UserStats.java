package be.kdg.ipj3.tictactoe.backend.domain.userstats;

import be.kdg.ipj3.tictactoe.backend.domain.UserId;

/**
 * Tracks game statistics per user for achievement evaluation.
 */
public class UserStats {
    private final UserId userId;
    private int gamesPlayed;
    private int wins;
    private int draws;

    public UserStats(UserId userId) {
        this.userId = userId;
        this.gamesPlayed = 0;
        this.wins = 0;
        this.draws = 0;
    }

    public UserStats(UserId userId, int gamesPlayed, int wins, int draws) {
        this.userId = userId;
        this.gamesPlayed = gamesPlayed;
        this.wins = wins;
        this.draws = draws;
    }

    public UserId getUserId() {
        return userId;
    }

    public int getGamesPlayed() {
        return gamesPlayed;
    }

    public int getWins() {
        return wins;
    }

    public int getDraws() {
        return draws;
    }

    public void incrementGamesPlayed() {
        this.gamesPlayed++;
    }

    public void incrementWins() {
        this.wins++;
    }

    public void incrementDraws() {
        this.draws++;
    }
}
