package be.kdg.ipj3.platform.backend.lobby.lobby.domain.lobby.player;

import be.kdg.ipj3.platform.backend.lobby.lobby.domain.session.SessionId;
import org.jmolecules.ddd.annotation.Entity;

@Entity
public class HumanPlayer {

    private final PlayerId playerId;
    private boolean isReady = false;

    public HumanPlayer(final PlayerId playerId) {
        this.playerId = playerId;
    }

    public HumanPlayer(final PlayerId playerId, final boolean isReady) {
        this.playerId = playerId;
        this.isReady = isReady;
    }

    // Setters & Updaters

    public void setReady(final boolean ready) {
        isReady = ready;
    }

    // Getters

    public PlayerId getPlayerId() {
        return playerId;
    }

    public boolean getIsReady() {
        return isReady;
    }
}