package be.kdg.ipj3.chess.backend.domain.match.events;

import be.kdg.ipj3.chess.backend.domain.DomainEvent;
import be.kdg.ipj3.chess.backend.domain.match.MatchId;
import be.kdg.ipj3.chess.backend.domain.match.MoveRecord;
import be.kdg.ipj3.chess.backend.domain.user.UserId;

public final class MoveMadeEvent extends DomainEvent {
    private final MatchId matchId;
    private final MoveRecord moveRecord;
    private final UserId playerId;

    public MoveMadeEvent(
            final MatchId matchId,
            final MoveRecord moveRecord,
            final UserId playerId
    ) {
        super();
        this.matchId = matchId;
        this.moveRecord = moveRecord;
        this.playerId = playerId;
    }

    // Getters

    public MatchId getMatchId() {
        return matchId;
    }

    public MoveRecord getMoveRecord() {
        return moveRecord;
    }

    public UserId getPlayerId() {
        return playerId;
    }
}
