package be.kdg.ipj3.chess.backend.domain.match.events;

import be.kdg.ipj3.chess.backend.domain.DomainEvent;
import be.kdg.ipj3.chess.backend.domain.match.MatchId;
import be.kdg.ipj3.chess.backend.domain.user.UserId;

public final class MatchStartedEvent extends DomainEvent {

    private final MatchId matchId;
    private final UserId whitePlayerId;
    private final UserId blackPlayerId;

    public MatchStartedEvent(final MatchId matchId, final UserId whitePlayerId, final UserId blackPlayerId) {
        super();
        this.matchId = matchId;
        this.whitePlayerId = whitePlayerId;
        this.blackPlayerId = blackPlayerId;
    }

    // Original constructor for backwards compatibility (used by existing tests/handlers)
    public MatchStartedEvent(final MatchId matchId) {
        this(matchId, null, null);
    }

    public MatchId getMatchId() {
        return matchId;
    }

    public UserId getWhitePlayerId() {
        return whitePlayerId;
    }

    public UserId getBlackPlayerId() {
        return blackPlayerId;
    }
}
