package be.kdg.ipj3.tictactoe.backend.domain.match;


import be.kdg.ipj3.tictactoe.backend.domain.UserId;
import be.kdg.ipj3.tictactoe.backend.domain.match.events.SymbolAssignedEvent;
import be.kdg.ipj3.tictactoe.backend.domain.session.SessionId;
import org.jmolecules.ddd.annotation.AggregateRoot;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;


@AggregateRoot
public class Match extends be.kdg.ipj3.tictactoe.backend.domain.common.AggregateRoot {
    private final MatchId id;
    private  Board board;
    private MatchType matchType;
    List<SessionId> sessionIds = new ArrayList<>();

    private UserId currentPlayer;
    private LocalDateTime turnStartedAt;
    private LocalDateTime turnEndsAt;

    // Only used for AI matches to know which symbol the AI has because there is no session for ai
    private Symbol aiSymbol;

    public Match(MatchId id, Board board, MatchType matchType, Symbol aiSymbol, UserId currentPlayer, LocalDateTime turnStartedAt, LocalDateTime turnEndsAt, List<SessionId> sessionIdList) {
        this.board = board;
        this.id = id;
        this.matchType = matchType;
        this.aiSymbol = aiSymbol;
        this.currentPlayer = currentPlayer;
        this.turnEndsAt = turnEndsAt;
        this.turnStartedAt = turnStartedAt;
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

        // Assign X and O randomly to the sessions (or player and AI)
        assignRandomSymbols();
    }

    private void assignRandomSymbols() {
        if (matchType == MatchType.PVP) {
            // Shuffle to randomize assignment
            List<SessionId> shuffled = new ArrayList<>(sessionIds);
            Collections.shuffle(shuffled);

            // First gets X, second gets O
            // Events get published in service!
            addDomainEvent(new SymbolAssignedEvent(shuffled.get(0), Symbol.X));
            addDomainEvent(new SymbolAssignedEvent(shuffled.get(1), Symbol.O));
            return;
        }

        if (matchType == MatchType.AI) {
            SessionId player = sessionIds.get(0);

            boolean playerIsX = new Random().nextBoolean();
            Symbol playerSymbol = playerIsX ? Symbol.X : Symbol.O;
            Symbol aiSymbol = playerIsX ? Symbol.O : Symbol.X;

            this.aiSymbol = aiSymbol;

            addDomainEvent(new SymbolAssignedEvent(player, playerSymbol));
        }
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

    public Symbol getAiSymbol() {
        return aiSymbol;
    }

    public UserId getCurrentPlayer() {
        return currentPlayer;
    }

    public LocalDateTime getTurnEndsAt() {
        return turnEndsAt;
    }

    public LocalDateTime getTurnStartedAt() {
        return turnStartedAt;
    }

}
