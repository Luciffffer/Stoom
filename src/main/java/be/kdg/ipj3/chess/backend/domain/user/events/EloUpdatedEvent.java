package be.kdg.ipj3.chess.backend.domain.user.events;

import be.kdg.ipj3.chess.backend.domain.DomainEvent;
import be.kdg.ipj3.chess.backend.domain.user.UserId;

public class EloUpdatedEvent extends DomainEvent {
    private final UserId userId;
    private final int oldElo;
    private final int newElo;

    public EloUpdatedEvent(UserId userId, int oldElo, int newElo) {
        super();
        this.userId = userId;
        this.oldElo = oldElo;
        this.newElo = newElo;
    }

    public UserId getUserId() {
        return userId;
    }

    public int getOldElo() {
        return oldElo;
    }

    public int getNewElo() {
        return newElo;
    }
}
