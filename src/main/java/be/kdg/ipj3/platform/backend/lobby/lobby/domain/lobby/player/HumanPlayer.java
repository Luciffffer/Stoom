package be.kdg.ipj3.platform.backend.lobby.lobby.domain.lobby.player;

import be.kdg.ipj3.platform.backend.lobby.lobby.domain.session.SessionId;
import org.jmolecules.ddd.annotation.Entity;

@Entity
public class HumanPlayer {

    private final PlayerId playerId;
    private SessionId sessionId;
    private boolean isReady = false;

    public HumanPlayer(PlayerId playerId) {
        this.playerId = playerId;
    }

    public HumanPlayer(PlayerId playerId, SessionId sessionId) {
        this.playerId = playerId;
        this.sessionId = sessionId;
    }

    // Setters & Updaters

    public void setReady(boolean ready) {
        isReady = ready;
    }

    public void assignSession(SessionId SessionId) {
        this.sessionId = SessionId;
    }

    // Getters

    public PlayerId getPlayerId() {
        return playerId;
    }

    public SessionId getSessionId() {
        return sessionId;
    }

    public boolean getIsReady() {
        return isReady;
    }
}