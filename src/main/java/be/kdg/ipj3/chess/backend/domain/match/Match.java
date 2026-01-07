package be.kdg.ipj3.chess.backend.domain.match;

import be.kdg.ipj3.chess.backend.domain.match.board.Board;
import be.kdg.ipj3.chess.backend.domain.match.board.Color;
import be.kdg.ipj3.chess.backend.domain.match.board.FENGenerator;
import be.kdg.ipj3.chess.backend.domain.match.board.Move;
import be.kdg.ipj3.chess.backend.domain.match.events.MatchFinishedEvent;
import be.kdg.ipj3.chess.backend.domain.match.events.MatchPlayersEloSetEvent;
import be.kdg.ipj3.chess.backend.domain.match.events.MatchStartedEvent;
import be.kdg.ipj3.chess.backend.domain.match.events.MoveMadeEvent;
import be.kdg.ipj3.chess.backend.domain.match.player.Player;
import be.kdg.ipj3.chess.backend.domain.match.service.GameStatusEvaluator;
import be.kdg.ipj3.chess.backend.domain.match.service.MoveValidator;
import be.kdg.ipj3.chess.backend.domain.user.UserId;
import jakarta.persistence.Id;
import org.jmolecules.ddd.annotation.AggregateRoot;

import java.time.Duration;
import java.time.Instant;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

@AggregateRoot
public class Match extends be.kdg.ipj3.chess.backend.domain.AggregateRoot {

    public static final Duration BLITZ_TIME_CONTROL = Duration.ofMinutes(5);
    public static final Duration ABANDONMENT_TIME_LIMIT = Duration.ofSeconds(30);

    @Id
    private final MatchId id;

    private Board board;
    private final List<MoveRecord> moveHistory;
    private final List<Long> repetitionHistory;

    // Players
    private final Player whitePlayer;
    private final Player blackPlayer;

    // State
    private MatchStatus status;
    private MatchResult result;

    private final Instant startedAt;
    private Instant lastMoveAt;
    private Instant endedAt;

    public Match(
            final MatchId id,
            final Board board,
            final List<MoveRecord> moveHistory,
            final List<Long> repetitionHistory,
            final Player whitePlayer,
            final Player blackPlayer,
            final MatchStatus status,
            final MatchResult result,
            final Instant startedAt,
            final Instant lastMoveAt,
            final Instant endedAt
    ) {
        this.id = id;
        this.board = board;
        this.moveHistory = moveHistory != null ? new ArrayList<>(moveHistory) : new ArrayList<>();
        this.repetitionHistory = repetitionHistory != null ? new ArrayList<>(repetitionHistory) : new ArrayList<>();
        this.whitePlayer = whitePlayer;
        this.blackPlayer = blackPlayer;
        this.status = status;
        this.result = result;
        this.startedAt = startedAt;
        this.lastMoveAt = lastMoveAt;
        this.endedAt = endedAt;
    }

    Match(
            final MatchId id,
            final Board board,
            final Player whitePlayer,
            final Player blackPlayer
    ) {
        this(
                id,
                board,
                new ArrayList<>(),
                new ArrayList<>(),
                whitePlayer,
                blackPlayer,
                MatchStatus.IN_PROGRESS,
                null,
                Instant.now(),
                null,
                null
        );
    }

    public static Match start(
            final MatchId id,
            final List<Player> players
    ) {
        validatePlayers(players);

        // Assign colors randomly to players
        List<Player> shuffledPlayers = new ArrayList<>(players);
        Collections.shuffle(shuffledPlayers);

        final Player whitePlayer = shuffledPlayers.get(0).resetForMatch(BLITZ_TIME_CONTROL);
        final Player blackPlayer = shuffledPlayers.get(1).resetForMatch(BLITZ_TIME_CONTROL);

        var match = new Match(
                id,
                Board.initialPosition(),
                whitePlayer,
                blackPlayer
        );

        match.addDomainEvent(new MatchStartedEvent(
                id,
                whitePlayer.isHuman() ? whitePlayer.getUserId() : null,
                blackPlayer.isHuman() ? blackPlayer.getUserId() : null
        ));
        return match;
    }

    // Setters & Updaters

    // =================================================================================
    // Time Management
    // =================================================================================

    public Instant calculateNextTimeOut() {
        if (!isOngoing()) return null;

        // Phase 1: Abandonment Phase
        if (moveHistory.size() < 2) {
            return lastMoveAt == null
                    ? startedAt.plus(ABANDONMENT_TIME_LIMIT)
                    : lastMoveAt.plus(ABANDONMENT_TIME_LIMIT);
        }

        // Phase 2: Blitz Phase (Active Timers)
        Player playerToMove = getNextToMovePlayer();
        if (playerToMove.isAi()) return Instant.now().plus(ABANDONMENT_TIME_LIMIT); // AI gets a 30s buffer
        return Instant.now().plus(playerToMove.getTimeRemaining());
    }

    public void handleTimeout() {
        if (!isOngoing()) return;
        Player playerWhoseTurnItIs = getNextToMovePlayer();
        Color winnerColor = playerWhoseTurnItIs.equals(whitePlayer) ? Color.BLACK : Color.WHITE;

        // Case 1: Abandonment Timeout
        if (moveHistory.size() < 2) {
            finishMatch(MatchResult.winner(
                    winnerColor,
                    TerminationReason.ABANDONMENT
            ));
            return;
        }

        // Case 2: Blitz Timeout (Flag Fall)
        // If we are here, the current player failed to move before their time expired.
        finishMatch(MatchResult.winner(winnerColor, TerminationReason.TIMEOUT));
    }

    // =================================================================================
    // Core Logic
    // =================================================================================

    public void makeMove(
            final Move move,
            final UserId userId,
            final MoveValidator moveValidator,
            final GameStatusEvaluator evaluator
    ) {
        verifyOngoing();

        var player = this.getHumanPlayer(userId);
        var playerColor = player.equals(whitePlayer) ? Color.WHITE : Color.BLACK;

        if (board.getToMove() != playerColor) {
            throw new IllegalArgumentException("It's not the player's turn to move.");
        }

        // 1. Validate the move
        moveValidator.validate(board, move, playerColor);

        // 2. Time Deduction logic
        Instant now = Instant.now();

        if (moveHistory.size() >= 2) {
            // Only deduct time if beyond abandonment phase
            Duration elapsed = Duration.between(lastMoveAt, now);
            player.consumeTime(elapsed);

            if (player.hasRunOutOfTime()) {
                handleTimeout();
                return;
            }
        }

        // 3. Apply the move
        board = board.apply(move);

        // 4. Update last move time
        lastMoveAt = now;

        // 5. Evaluate position & update history
        var status = evaluator.evaluate(board, playerColor.opposite());

        var moveRecord = updateMatchHistory(
                status == GameStatusEvaluator.BoardState.CHECK,
                status == GameStatusEvaluator.BoardState.CHECKMATE
        );

        switch (status) {
            case CHECKMATE -> this.checkmate(board.getToMove().opposite());
            case STALEMATE -> this.stalemate();
            case DRAW_INSUFFICIENT_MATERIAL -> this.finishMatch(MatchResult.draw(TerminationReason.INSUFFICIENT_MATERIAL));
            case DRAW_FIFTY_MOVE_RULE -> this.finishMatch(MatchResult.draw(TerminationReason.FIFTY_MOVE_RULE));
        }

        evaluateDrawByRepetition();

        if (!isOngoing()) return;

        // Send domain event
        this.addDomainEvent(new MoveMadeEvent(
                this.id,
                moveRecord,
                userId
        ));
    }

    public void makeAiMove(
            final Move move,
            final MoveValidator moveValidator,
            final GameStatusEvaluator evaluator
    ) {
        verifyOngoing();

        // 1. Ensure it's AI's turn
        var aiPlayer = getNextToMovePlayer();
        if (!aiPlayer.isAi()) {
            throw new IllegalArgumentException("It's not the AI player's turn to move.");
        }

        // Validate the move
        moveValidator.validate(board, move, board.getToMove());

        // Apply the move
        board = board.apply(move);

        lastMoveAt = Instant.now();

        // Evaluate position & update history
        var status = evaluator.evaluate(board, board.getToMove());

        var moveRecord = updateMatchHistory(
                status == GameStatusEvaluator.BoardState.CHECK,
                status == GameStatusEvaluator.BoardState.CHECKMATE
        );

        switch (status) {
            case CHECKMATE -> this.checkmate(board.getToMove().opposite());
            case STALEMATE -> this.stalemate();
            case DRAW_INSUFFICIENT_MATERIAL -> this.finishMatch(MatchResult.draw(TerminationReason.INSUFFICIENT_MATERIAL));
            case DRAW_FIFTY_MOVE_RULE -> this.finishMatch(MatchResult.draw(TerminationReason.FIFTY_MOVE_RULE));
        }

        evaluateDrawByRepetition();

        if (!isOngoing()) return;

        this.addDomainEvent(new MoveMadeEvent(
                this.id,
                moveRecord,
                null
        ));
    }

    public void resign(
            final UserId userId
    ) {
        verifyOngoing();
        var player = this.getHumanPlayer(userId);
        var winner = player.equals(whitePlayer) ? Color.BLACK : Color.WHITE;

        finishMatch(MatchResult.winner(
                winner,
                TerminationReason.RESIGNATION
        ));
    }

    public void checkmate(
            final Color winner
    ) {
        verifyOngoing();
        finishMatch(MatchResult.winner(
                winner,
                TerminationReason.CHECKMATE
        ));
    }

    public void stalemate() {
        verifyOngoing();
        finishMatch(MatchResult.draw(
                TerminationReason.STALEMATE
        ));
    }

    public void abort() {
        verifyOngoing();
        finishMatch(MatchResult.draw(TerminationReason.SERVER_ERROR));
    }

    private void finishMatch(MatchResult result) {
        if (this.status == MatchStatus.FINISHED) return;

        this.status = MatchStatus.FINISHED;
        this.result = result;
        this.endedAt = Instant.now();

        this.addDomainEvent(new MatchFinishedEvent(
                this.id,
                this.result,
                FENGenerator.generate(this.board),
                this.startedAt,
                this.endedAt,
                this.whitePlayer.isHuman() ? new MatchFinishedEvent.PlayerData(
                        this.whitePlayer.getUserId(),
                        this.whitePlayer.getTimeRemaining()
                ) : null,
                this.blackPlayer.isHuman() ? new MatchFinishedEvent.PlayerData(
                        this.blackPlayer.getUserId(),
                        this.blackPlayer.getTimeRemaining()
                ) : null,
                !this.moveHistory.isEmpty() ? this.moveHistory.getLast() : null
        ));
    }

    public void setPlayerEloData(int whiteStartingElo, int whiteEloDelta, int blackStartingElo, int blackEloDelta) {
        if (isOngoing()) {
            throw new IllegalStateException("Cannot set Elo data for ongoing match.");
        }
        this.whitePlayer.setEloData(whiteStartingElo, whiteEloDelta);
        this.blackPlayer.setEloData(blackStartingElo, blackEloDelta);

        this.addDomainEvent(new MatchPlayersEloSetEvent(
                this.id
        ));
    }

    // Getters

    public MatchId getId() {
        return id;
    }

    public Board getBoard() {
        return board;
    }

    public List<MoveRecord> getMoveHistory() {
        return Collections.unmodifiableList(moveHistory);
    }

    public List<Long> getRepetitionHistory() {
        return Collections.unmodifiableList(repetitionHistory);
    }

    public Player getWhitePlayer() {
        return whitePlayer;
    }

    public Player getBlackPlayer() {
        return blackPlayer;
    }

    public MatchStatus getStatus() {
        return status;
    }

    public MatchResult getResult() {
        return result;
    }

    public Instant getStartedAt() {
        return startedAt;
    }

    public Instant getLastMoveAt() {
        return lastMoveAt;
    }

    public Instant getEndedAt() {
        return endedAt;
    }

    public boolean hasPlayer(UserId userId) {
        if (whitePlayer.isHuman() && whitePlayer.getUserId().equals(userId)) {
            return true;
        }

        if (blackPlayer.isHuman() && blackPlayer.getUserId().equals(userId)) {
            return true;
        }

        return false;
    }

    public Player getHumanPlayer(UserId userId) {
        if (whitePlayer.isHuman() && whitePlayer.getUserId().equals(userId)) {
            return whitePlayer;
        }

        if (blackPlayer.isHuman() && blackPlayer.getUserId().equals(userId)) {
            return blackPlayer;
        }

        throw new IllegalArgumentException("User is not a player in this match.");
    }

    public boolean isOngoing() {
        return status == MatchStatus.IN_PROGRESS;
    }

    public Player getNextToMovePlayer() {
        var nextColor = board.getToMove();
        return nextColor == Color.WHITE ? whitePlayer : blackPlayer;
    }

    public MoveRecord getLastMoveRecord() {
        if (moveHistory.isEmpty()) {
            return null;
        }
        return moveHistory.getLast();
    }

    public int getMoveNumber() {
        return moveHistory.size();
    }

    // Helpers

    private static void validatePlayers(List<Player> players) {
        if (players.size() != 2) {
            throw new IllegalArgumentException("A match must have exactly 2 players.");
        }

        // Validate players are not null
        if (players.get(0) == null || players.get(1) == null) {
            throw new IllegalArgumentException("Players cannot be null.");
        }

        // Validate players are distinct
        if (players.get(0).equals(players.get(1))) {
            throw new IllegalArgumentException("Players must be distinct.");
        }

        // Validate players are not both AI
        if (players.get(0).isAi() && players.get(1).isAi()) {
            throw new IllegalArgumentException("At least one player must be human.");
        }
    }

    private void verifyOngoing() {
        if (!isOngoing()) {
            throw new IllegalStateException("Match is not ongoing.");
        }
    }

    private MoveRecord updateMatchHistory(boolean isCheck, boolean isCheckmate) {
        long positionHash = ZobristCalculator.calculate(this.board);
        this.repetitionHistory.add(positionHash);

        // We love data
        var moveRecord = MoveRecord.fromLastMove(
                board.getLastAppliedMove(),
                moveHistory.size() / 2 + 1,
                this.board.toFen(),
                isCheck,
                isCheckmate
        );

        this.moveHistory.add(moveRecord);
        return moveRecord;
    }

    private void evaluateDrawByRepetition() {
        long positionHash = ZobristCalculator.calculate(this.board);

        int occurrences = Collections.frequency(repetitionHistory, positionHash);
        if (occurrences >= 3) {
            finishMatch(MatchResult.draw(
                    TerminationReason.THREEFOLD_REPETITION
            ));
        }
    }

}
