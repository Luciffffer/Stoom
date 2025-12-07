package be.kdg.ipj3.chess.backend.domain.match;

import be.kdg.ipj3.chess.backend.domain.match.player.Player;
import jakarta.persistence.Id;
import org.jmolecules.ddd.annotation.AggregateRoot;

import java.time.Duration;
import java.time.Instant;

@AggregateRoot
public class Match extends be.kdg.ipj3.chess.backend.domain.AggregateRoot {

    public static final Duration BLITZ_TIME_CONTROL = Duration.ofMinutes(5);

    @Id
    private final MatchId id;

    // Players
    private Player whitePlayer;
    private Player blackPlayer;

    // Timeline
    private Instant startedAt;
    private Instant endedAt;

    public Match(
            final MatchId id,
            final Player whitePlayer,
            final Player blackPlayer,
            final Instant startedAt,
            final Instant endedAt
    ) {
        this.id = id;
        this.whitePlayer = whitePlayer;
        this.blackPlayer = blackPlayer;
        this.startedAt = startedAt;
        this.endedAt = endedAt;
    }

    public static Match start(
            final MatchId id,
            final Player whitePlayer,
            final Player blackPlayer
    ) {
        final Instant now = Instant.now();
        return new Match(
                id,
                whitePlayer,
                blackPlayer,
                now,
                null
        );
    }

    // Getters

    public MatchId getId() {
        return id;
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

    public Instant getEndedAt() {
        return endedAt;
    }

}
