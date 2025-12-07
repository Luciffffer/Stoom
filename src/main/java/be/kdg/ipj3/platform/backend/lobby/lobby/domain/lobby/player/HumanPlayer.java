package be.kdg.ipj3.platform.backend.lobby.lobby.domain.lobby.player;

import be.kdg.ipj3.platform.backend.lobby.lobby.domain.session.SessionId;
import org.jmolecules.ddd.annotation.Entity;

@Entity
public class HumanPlayer {

    private final PlayerId playerId;
    private SessionId sessionId;
    private boolean isReady = false;

    public HumanPlayer(final PlayerId playerId) {
        this.playerId = playerId;
    }

    public HumanPlayer(final PlayerId playerId, final SessionId sessionId) {
        this.playerId = playerId;
        this.sessionId = sessionId;
    }

    public HumanPlayer(final PlayerId playerId, final SessionId sessionId, final boolean isReady) {
        this.playerId = playerId;
        this.sessionId = sessionId;
        this.isReady = isReady;
    }

    // Setters & Updaters

    public void setReady(final boolean ready) {
        isReady = ready;
    }

    public void assignSession(final SessionId SessionId) {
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