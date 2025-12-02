package be.kdg.ipj3.tictactoe.backend.domain.match.events;


import be.kdg.ipj3.tictactoe.backend.domain.common.DomainEvent;
import be.kdg.ipj3.tictactoe.backend.domain.match.MatchId;
import be.kdg.ipj3.tictactoe.backend.domain.session.SessionId;

public class WinnerDeclaredEvent extends DomainEvent {
    private final MatchId matchId;
    private final SessionId winnerSessionId;
    private final SessionId loserSessionId;

    public WinnerDeclaredEvent(MatchId matchId, SessionId loserSessionId, SessionId winnerSessionId) {
        this.matchId = matchId;
        this.loserSessionId = loserSessionId;
        this.winnerSessionId = winnerSessionId;
    }

    public MatchId getMatchId() { return matchId; }
    public SessionId getWinnerSessionId() { return winnerSessionId; }
    public SessionId getLoserSessionId() { return loserSessionId; }
}