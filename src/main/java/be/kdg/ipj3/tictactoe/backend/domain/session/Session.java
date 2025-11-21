package be.kdg.ipj3.tictactoe.backend.domain.session;

import be.kdg.ipj3.tictactoe.backend.domain.UserId;
import org.apache.catalina.User;

public class Session {
    private final SessionId id;

    private final UserId userId;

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
}
