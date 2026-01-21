package be.kdg.ipj3.tictactoe.backend.domain.match.events;

import be.kdg.ipj3.tictactoe.backend.domain.common.DomainEvent;
import be.kdg.ipj3.tictactoe.backend.domain.match.MatchId;
import be.kdg.ipj3.tictactoe.backend.domain.match.Symbol;
import be.kdg.ipj3.tictactoe.backend.domain.session.SessionId;

public class MovePlayedEvent extends DomainEvent {
    private final MatchId matchId;
    private final SessionId playedBy;
    private final int row;
    private final int col;
    private final Symbol symbol;
    private final SessionId nextPlayerId;

    public MovePlayedEvent(MatchId matchId, SessionId playedBy, int row, int col, Symbol symbol, SessionId nextPlayerId) {
        this.matchId = matchId;
        this.playedBy = playedBy;
        this.row = row;
        this.col = col;
        this.symbol = symbol;
        this.nextPlayerId = nextPlayerId;
    }



    public MatchId getMatchId() { return matchId; }
    public SessionId getPlayedBy() { return playedBy; }
    public int getRow() { return row; }
    public int getCol() { return col; }
    public Symbol getSymbol() { return symbol; }
    public SessionId getNextPlayerId() { return nextPlayerId; }
}