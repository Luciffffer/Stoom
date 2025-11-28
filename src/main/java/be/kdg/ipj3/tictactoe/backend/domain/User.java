package be.kdg.ipj3.tictactoe.backend.domain;

public class User {
    UserId userId;
    String username;

    public User(UserId userId, String username) {
        this.userId = userId;
        this.username = username;
    }

    public UserId getUserId() {
        return userId;
    }

    public String getUsername() {
        return username;
    }
}
