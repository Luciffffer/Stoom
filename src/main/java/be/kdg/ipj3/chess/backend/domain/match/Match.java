package be.kdg.ipj3.chess.backend.domain.match;

import be.kdg.ipj3.chess.backend.domain.match.board.Board;
import be.kdg.ipj3.chess.backend.domain.match.player.Player;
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

    @Id
    private final MatchId id;

    private Board board;

    // Players
    private Player whitePlayer;
    private Player blackPlayer;

    // Timeline
    private Instant startedAt;
    private Instant lastMoveAt;
    private Instant endedAt;

    public Match(
            final MatchId id,
            final Board board,
            final Player whitePlayer,
            final Player blackPlayer,
            final Instant startedAt,
            final Instant lastMoveAt,
            final Instant endedAt
    ) {
        this.id = id;
        this.board = board;
        this.whitePlayer = whitePlayer;
        this.blackPlayer = blackPlayer;
        this.startedAt = startedAt;
        this.lastMoveAt = lastMoveAt;
        this.endedAt = endedAt;
    }

    private Match(
            final MatchId id,
            final Board board,
            final Player whitePlayer,
            final Player blackPlayer
    ) {
        this(id, board, whitePlayer, blackPlayer, Instant.now(), null, null);
    }

    public static Match start(
            final MatchId id,
            final List<Player> players
    ) {
        validatePlayers(players);

        // Assign colors randomly
        List<Player> shuffledPlayers = new ArrayList<>(players);
        Collections.shuffle(shuffledPlayers);

        final Player whitePlayer = shuffledPlayers.get(0).resetForMatch(BLITZ_TIME_CONTROL);
        final Player blackPlayer = shuffledPlayers.get(1).resetForMatch(BLITZ_TIME_CONTROL);

        return new Match(
                id,
                Board.initialPosition(),
                whitePlayer,
                blackPlayer
        );
    }

    // Getters

    public MatchId getId() {
        return id;
    }

    public Board getBoard() {
        return board;
    }

    public Player getWhitePlayer() {
        return whitePlayer;
    }

    public Player getBlackPlayer() {
        return blackPlayer;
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

    public boolean isOngoing() {
        return endedAt == null;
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

}
