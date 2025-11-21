package be.kdg.ipj3.tictactoe.backend.domain.match;


import be.kdg.ipj3.tictactoe.backend.domain.session.SessionId;
import org.jmolecules.ddd.annotation.AggregateRoot;

import java.util.ArrayList;
import java.util.List;


@AggregateRoot
public class Match extends be.kdg.ipj3.tictactoe.backend.domain.common.AggregateRoot {
    private final MatchId id;
    private  Board board;
    private MatchType matchType;
    List<SessionId> sessionIds = new ArrayList<>();

    public Match(MatchId id, Board board, MatchType matchType, List<SessionId> sessionIdList) {
        this.board = board;
        this.id = id;
        this.matchType = matchType;
        this.sessionIds.addAll(sessionIdList);
    }

    public void startGame(List<SessionId> sessions, MatchType matchType) {
        this.sessionIds.addAll(sessions);
        this.matchType = matchType;

        // create new board
        this.board = new Board( BoardId.create());
    }


    public Board getBoard() {
        return board;
    }

    public MatchId getId() {
        return id;
    }

    public MatchType getMatchType() {
        return matchType;
    }

    public List<SessionId> getSessionIds() {
        return sessionIds;
    }
}
