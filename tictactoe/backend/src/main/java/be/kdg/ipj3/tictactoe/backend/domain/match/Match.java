package be.kdg.ipj3.tictactoe.backend.domain.match;

import be.kdg.ipj3.tictactoe.backend.domain.match.events.*;
import be.kdg.ipj3.tictactoe.backend.domain.match.exceptions.InvalidMoveException;
import be.kdg.ipj3.tictactoe.backend.domain.match.exceptions.MatchAlreadyFinishedException;
import be.kdg.ipj3.tictactoe.backend.domain.match.exceptions.NotYourTurnException;
import be.kdg.ipj3.tictactoe.backend.domain.session.SessionId;
import org.jmolecules.ddd.annotation.AggregateRoot;

import java.time.Instant;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;

@AggregateRoot
public class Match extends be.kdg.ipj3.tictactoe.backend.domain.common.AggregateRoot {
    private final MatchId id;
    private Board board;
    private MatchType matchType;
    List<SessionId> sessionIds = new ArrayList<>();

    // Only used for AI matches to know which symbol the AI has because there is no session for ai
    private Symbol aiSymbol;

    // AI difficulty (bot ID) for AI matches
    private String aiDifficulty;

    protected SessionId currentPlayer;
    private Instant turnStartedAt;
    private Instant turnEndsAt;
    private SessionId winner;
    private boolean isOver = false;
    private boolean isDraw = false;
    private Instant matchStartedAt;

    public Match(MatchId id, Board board, MatchType matchType, Symbol aiSymbol, String aiDifficulty, SessionId currentPlayer, Instant turnStartedAt, Instant turnEndsAt, List<SessionId> sessionIdList, SessionId winner, boolean isOver, boolean isDraw, Instant matchStartedAt) {
        this.board = board;
        this.id = id;
        this.matchType = matchType;
        this.aiSymbol = aiSymbol;
        this.aiDifficulty = aiDifficulty;
        this.currentPlayer = currentPlayer;
        this.turnEndsAt = turnEndsAt;
        this.turnStartedAt = turnStartedAt;
        this.sessionIds.addAll(sessionIdList);
        this.winner = winner;
        this.isOver = isOver;
        this.isDraw = isDraw;
        this.matchStartedAt = matchStartedAt;
    }

    public Match() {
        this.id = MatchId.create();
        this.board = new Board(BoardId.create());
    }

    public void startGame(List<SessionId> sessions, MatchType matchType, String aiDifficulty) {
        this.aiDifficulty = aiDifficulty;
        if (this.sessionIds.size() > 0) {
            throw new IllegalStateException("Match has already started");
        }
        if (sessions == null || sessions.isEmpty()) {
            throw new IllegalArgumentException("Cannot start a match without sessions");
        }

        if (matchType == MatchType.AI && sessions.size() != 1) {
            throw new IllegalArgumentException("AI matches must have exactly one session");
        }

        if (matchType == MatchType.PVP && sessions.size() != 2) {
            throw new IllegalArgumentException("PVP matches must have exactly two sessions");
        }

        this.sessionIds.addAll(sessions);
        this.matchType = matchType;
        this.board = new Board(BoardId.create());
        this.matchStartedAt = Instant.now();

        // Assign X and O randomly to the sessions (or player and AI)
        assignRandomSymbols();
        // Publish match started event for analytics
        addDomainEvent(new MatchStartedEvent(this.id, this.sessionIds));
    }

    protected void assignRandomSymbols() {
        if (matchType == MatchType.PVP) {
            // Shuffle to randomize assignment
            List<SessionId> shuffled = new ArrayList<>(sessionIds);
            Collections.shuffle(shuffled);

            // First gets X, second gets O
            // Events get published in service!
            addDomainEvent(new SymbolAssignedEvent(shuffled.get(0), Symbol.X));
            addDomainEvent(new SymbolAssignedEvent(shuffled.get(1), Symbol.O));

            // set current player to the one with X
            this.currentPlayer = shuffled.get(0);
            resetTurnTimes();

            return;
        }

        if (matchType == MatchType.AI) {
            SessionId player = sessionIds.get(0);

            // Human is ALWAYS X, AI ALWAYS O
            addDomainEvent(new SymbolAssignedEvent(player, Symbol.X));
            this.aiSymbol = Symbol.O;

            // human always starts
            this.currentPlayer = player;
            resetTurnTimes();
        }
    }

    private void resetTurnTimes() {
        this.turnStartedAt = Instant.now();
        this.turnEndsAt = this.turnStartedAt.plusSeconds(30);
    }

    private SessionId peekNextPlayer() {
        if (sessionIds == null || sessionIds.isEmpty()) return null;

        if (matchType == MatchType.AI) {
            SessionId human = sessionIds.get(0);
            if (currentPlayer == null) return human;
            else return null; // current human played -> AI next -> represent as null
        }

        // Two humans (PVP) -> return the other session id
        return sessionIds.stream()
                .filter(sid -> !sid.equals(this.currentPlayer))
                .findFirst()
                .orElse(null);
    }

    public SessionId getOpponentOf(SessionId sessionId) {
        return sessionIds.stream()
                .filter(s -> !s.equals(sessionId))
                .findFirst()
                .orElse(null);
    }

    public void makeMove(SessionId sessionId, Symbol symbol, int row, int col) {
        doMove(sessionId, symbol, row, col, true);
    }

    public void makeAiMove(Symbol symbol, int row, int col) {
        doMove(null, symbol, row, col, false);
    }

    private void doMove(SessionId sessionId, Symbol symbol, int row, int col, boolean enforceTurnForHuman) {
        if (isOver) {
            throw new MatchAlreadyFinishedException("Match already finished");
        }

        // 1) invalid move OR out of bounds
        if (!board.isValidMove(row, col)) {
            throw new InvalidMoveException("Invalid move - cell occupied or out of bounds");
        }

        // 2) Turn check: different for human vs AI
        if (enforceTurnForHuman) {
            // Human path
            if (currentPlayer == null) {
                throw new IllegalStateException("It's not a human player's turn (AI turn)");
            }

            if (!currentPlayer.equals(sessionId)) {
                throw new NotYourTurnException("Not your turn: " + sessionId);
            }
        } else {
            // AI path
            // expected: AI match, currentPlayer == null
            if (matchType != MatchType.AI) {
                throw new IllegalStateException("AI move not allowed in non-AI match");
            }
            if (currentPlayer != null) {
                throw new IllegalStateException("AI move not allowed when a human is expected to play");
            }
        }

        // Who has played
        SessionId playedBy = enforceTurnForHuman ? this.currentPlayer : null;

        // determine next player before changing currentt
        SessionId nextPlayer = peekNextPlayer();

        // Apply move on board
        board.makeMove(row, col, symbol);

        // Winner?
        if (board.isWinner(symbol)) {
            this.winner = playedBy; // If it's AI it stays null
            this.isOver = true;

            // nextPlayerId = null because game is done
            addDomainEvent(new MovePlayedEvent(
                    this.id,
                    playedBy,
                    row,
                    col,
                    symbol,
                    null
            ));

            SessionId winnerSessionId = playedBy; // playedBy *is* SessionId
            SessionId loserSessionId = this.sessionIds.stream()
                    .filter(id -> !id.equals(winnerSessionId))
                    .findFirst()
                    .orElse(null);

            addDomainEvent(new WinnerDeclaredEvent(
                    this.id,
                    winnerSessionId,
                    loserSessionId
            ));

            return;
        }

        // Draw?
        if (board.isDraw()) {
            this.isOver = true;
            this.isDraw = true;

            addDomainEvent(new MovePlayedEvent(this.id, playedBy, row, col, symbol, null));
            addDomainEvent(new DrawEvent(this.id, this.sessionIds));
            return;
        }

        // Normal move
        addDomainEvent(new MovePlayedEvent(this.id, playedBy, row, col, symbol, nextPlayer));

        //Switch player (if AI: null -> human, if PVP: p1 <-> p2)
        switchPlayer();
    }

    public void switchPlayer() {
        if (sessionIds.size() < 1) return;

        // Game against AI
        if (matchType == MatchType.AI) {
            if (this.currentPlayer == null) {
                SessionId human = sessionIds.get(0);

                this.currentPlayer = human; // AI -> human
            } else {
                this.currentPlayer = null;  // human -> AI (represent AI by null)
            }
            resetTurnTimes();
            return;
        }

        // Two players: switch to the other session
        this.currentPlayer = sessionIds.stream()
                .filter(sid -> !sid.equals(this.currentPlayer))
                .findFirst()
                .orElse(null);
        resetTurnTimes();
    }

    public void abandonDueToTimeout(SessionId expiredPlayer) {
        if (isOver) return; // already finished

        // Determine winner = opponent
        SessionId winner = sessionIds.stream()
                .filter(sid -> !sid.equals(expiredPlayer))
                .findFirst()
                .orElse(null); // null only in AI case where expired is human and winner is AI

        this.winner = winner;
        this.isOver = true;

        addDomainEvent(
                new AbandonedEvent(
                        this.id,
                        winner,
                        expiredPlayer,
                        "Opponent did not play within 30 seconds"
                )
        );
    }

    public void resign(SessionId resigner) {
        if (isOver) return;

        // opponent = anyone except resigner (or null for AI)
        SessionId winner = sessionIds.stream()
                .filter(s -> !s.equals(resigner))
                .findFirst()
                .orElse(null);

        this.winner = winner;
        this.isOver = true;

        addDomainEvent(new AbandonedEvent(
                this.id,
                winner,
                resigner,
                "Player resigned"
        ));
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

    public String getAiDifficulty() {
        return aiDifficulty;
    }

    public SessionId getCurrentPlayer() {
        return currentPlayer;
    }

    public boolean getIsOver() {
        return isOver;
    }

    public boolean getIsDraw() {
        return isDraw;
    }

    public Instant getTurnEndsAt() {
        return turnEndsAt;
    }

    public Instant getTurnStartedAt() {
        return turnStartedAt;
    }

    public SessionId getWinner() {
        return winner;
    }

    public Instant getMatchStartedAt() {
        return matchStartedAt;
    }

    public void _setCurrentPlayerForTest(SessionId id) {
        this.currentPlayer = id;
    }

    public void _setTurnEndsAtForTest(Instant t) {
        this.turnEndsAt = t;
    }
}
