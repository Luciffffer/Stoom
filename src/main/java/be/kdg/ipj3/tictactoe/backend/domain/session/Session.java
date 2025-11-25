package be.kdg.ipj3.tictactoe.backend.domain.session;

import be.kdg.ipj3.tictactoe.backend.domain.UserId;
import be.kdg.ipj3.tictactoe.backend.domain.match.Symbol;
import org.apache.catalina.User;

public class Session {
    private final SessionId id;

    private final UserId userId;

    // Projection of username for easier access
    private final String username;

    // For game logic, not used to return session info to platform
    private Symbol symbol;


    public Session(SessionId id, UserId userId, String username) {
        this.id = id;
        this.userId = userId;
        this.username = username;
    }

    public Session(SessionId id, UserId userId, String username, Symbol symbol) {
        this.id = id;
        this.userId = userId;
        this.username = username;
        this.symbol = symbol;
    }


    public SessionId getId(){
        return id;
    }

    public UserId getUserId(){
        return userId;
    }

    public Symbol getSymbol() {
        return symbol;
    }

    public String getUsername() {
        return username;
    }

    public void assignSymbol(Symbol symbol) {
        if(this.symbol != null) {
            throw new IllegalStateException("Symbol already assigned to session " + id);
        }
        if(symbol == null) {
            throw new IllegalArgumentException("Assigned symbol cannot be null for session " + id);
        }
        this.symbol = symbol;
    }
}
