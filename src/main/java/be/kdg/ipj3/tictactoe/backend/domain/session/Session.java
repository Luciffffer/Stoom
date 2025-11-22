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


    public SessionId getId(){
        return id;
    }

    public UserId getUserId(){
        return userId;
    }

    public void assignSymbol(Symbol symbol) {
        this.symbol = symbol;
    }
}
