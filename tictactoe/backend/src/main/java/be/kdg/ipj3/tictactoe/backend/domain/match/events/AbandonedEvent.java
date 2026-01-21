package be.kdg.ipj3.tictactoe.backend.domain.match.events;

import be.kdg.ipj3.tictactoe.backend.domain.common.DomainEvent;
import be.kdg.ipj3.tictactoe.backend.domain.match.MatchId;
import be.kdg.ipj3.tictactoe.backend.domain.session.SessionId;

public class AbandonedEvent extends DomainEvent {

    private final MatchId matchId;
    private final SessionId winner;
    private final SessionId loser;
    private final String reason;

    public AbandonedEvent(MatchId matchId, SessionId winner, SessionId loser, String reason) {
        this.matchId = matchId;
        this.winner = winner;
        this.loser = loser;
        this.reason = reason;
    }

    public MatchId getMatchId() {
        return matchId;
    }

    public SessionId getWinner() {
        return winner;
    }

    public SessionId getLoser() {
        return loser;
    }

    public String getReason() {
        return reason;
    }
}