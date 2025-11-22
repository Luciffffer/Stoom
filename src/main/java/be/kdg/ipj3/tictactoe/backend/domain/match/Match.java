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

    public Match() {
        this.id = MatchId.create();
        this.board = new Board(BoardId.create());
    }



    public void startGame(List<SessionId> sessions, MatchType matchType) {
        if (this.sessionIds.size() > 0) {
            throw new IllegalStateException("Match has already started");
        }
        if (sessions == null || sessions.isEmpty()) {
            throw new IllegalArgumentException("Cannot start a match without sessions");
        }

        if(matchType == MatchType.AI && sessions.size() != 1) {
            throw new IllegalArgumentException("AI matches must have exactly one session");
        }

        if(matchType == MatchType.PVP && sessions.size() != 2) {
            throw new IllegalArgumentException("PVP matches must have exactly two sessions");
        }

        this.sessionIds.addAll(sessions);
        this.matchType = matchType;
        this.board = new Board(BoardId.create());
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
        return List.copyOf(sessionIds); // immutable copy
    }

}
