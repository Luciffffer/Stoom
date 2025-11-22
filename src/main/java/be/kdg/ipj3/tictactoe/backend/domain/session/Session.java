package be.kdg.ipj3.tictactoe.backend.domain.session;

import be.kdg.ipj3.tictactoe.backend.domain.UserId;
import be.kdg.ipj3.tictactoe.backend.domain.match.Symbol;
import org.apache.catalina.User;

public class Session {
    private final SessionId id;

    private final UserId userId;

    // For game logic, not used to return session info to platform
    private Symbol symbol;


    public Session(SessionId id, UserId userId) {
        this.id = id;
        this.userId = userId;
    }

    public Session(SessionId id, UserId userId, Symbol symbol) {
        this.id = id;
        this.userId = userId;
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
