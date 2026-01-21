package be.kdg.ipj3.anticorruptionlayer.domain.match;

import be.kdg.ipj3.anticorruptionlayer.domain.match.events.MatchFinishedEvent;
import be.kdg.ipj3.anticorruptionlayer.domain.match.events.MatchIntegrityEvent;
import be.kdg.ipj3.anticorruptionlayer.domain.match.events.MatchStartedEvent;
import org.jmolecules.ddd.annotation.AggregateRoot;
import org.jmolecules.ddd.annotation.Identity;

import java.time.Instant;
import java.util.List;

@AggregateRoot
public class Match extends be.kdg.ipj3.anticorruptionlayer.domain.AggregateRoot {

    @Identity
    private final MatchId id;

    // Players
    private List<UserId> players;
    private UserId whitePlayerId;
    private UserId blackPlayerId;

    // State
    private MatchResult result;
    private MatchStatus status;

    private Instant startedAt;
    private Instant lastActivityAt;
    private Instant endedAt;

    public Match(
            final MatchId id,
            final MatchStatus status,
            final MatchResult result,
            final Instant startedAt,
            final Instant lastActivityAt,
            final Instant endedAt,
            final List<UserId> players,
            final UserId whitePlayerId,
            final UserId blackPlayerId
    ) {
        this.id = id;
        this.status = status;
        this.result = result;
        this.startedAt = startedAt;
        this.lastActivityAt = lastActivityAt;
        this.endedAt = endedAt;
        this.players = players;
        this.whitePlayerId = whitePlayerId;
        this.blackPlayerId = blackPlayerId;
    }


    public static Match start(MatchId matchId, List<UserId> users) {
        var now = Instant.now();
        var match = new Match(
                matchId,
                MatchStatus.IN_PROGRESS,
                null,
                now,
                now,
                null,
                users,
                null,
                null);

        match.addDomainEvent(new MatchStartedEvent(matchId));
        return match;
    }

    // Getters

    public MatchId getId() {
        return id;
    }

    public List<UserId> getPlayers() {
        return players;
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

    public Instant getLastActivityAt() {
        return lastActivityAt;
    }

    public Instant getEndedAt() {
        return endedAt;
    }

    public void recordActivity(Instant activityTime) {
        if (this.lastActivityAt == null || activityTime.isAfter(this.lastActivityAt)) {
            this.lastActivityAt = activityTime;
        }
    }

    public boolean hasPlayer(UserId userId) {
        return players.contains(userId);
    }

    public boolean hasIntegrityViolation() {
        if (whitePlayerId == null || blackPlayerId == null) {
            return false; // No integrity issue if players are not yet assigned
        }

        if (!players.contains(whitePlayerId)) {
            return true;
        }

        if (!players.contains(blackPlayerId)) {
            return true;
        }

        return false;
    }

    public void win(UserId winnerId) {
        if (hasIntegrityViolation()) {
            throw new IllegalStateException("Match with integrity violation cannot be finished");
        }

        if (this.status != MatchStatus.IN_PROGRESS) {
            throw new IllegalStateException("Match is not in progress");
        }
        if (!players.contains(winnerId)) {
            throw new IllegalArgumentException("Winner must be one of the match players");
        }

        if (winnerId == blackPlayerId) {
            this.result = MatchResult.winner(Color.BLACK);
        } else if (winnerId == whitePlayerId) {
            this.result = MatchResult.winner(Color.WHITE);
        } else {
            throw new IllegalArgumentException("Winner must be either the white or black player currently assigned to the match.");
        }

        // No throw for when

        this.status = MatchStatus.FINISHED;
        this.endedAt = Instant.now();

        this.addDomainEvent(new MatchFinishedEvent(this.id,
                this.result,
                this.startedAt,
                this.endedAt,
                this.whitePlayerId,
                this.blackPlayerId
        ));
    }

    public void draw() {
        if (hasIntegrityViolation()) {
            throw new IllegalStateException("Match with integrity violation cannot be finished");
        }
        if (this.status != MatchStatus.IN_PROGRESS) {
            throw new IllegalStateException("Match is not in progress");
        }
        this.result = MatchResult.draw();
        this.status = MatchStatus.FINISHED;
        this.endedAt = Instant.now();

        this.addDomainEvent(new MatchFinishedEvent(this.id,
                this.result,
                this.startedAt,
                this.endedAt,
                this.whitePlayerId,
                this.blackPlayerId
        ));
    }

    public UserId getWhitePlayerId() {
        return whitePlayerId;
    }

    public UserId getBlackPlayerId() {
        return blackPlayerId;
    }

    public void updatePlayers(UserId whitePlayer, UserId blackPlayer) {
        this.whitePlayerId = whitePlayer;
        this.blackPlayerId = blackPlayer;

        if (hasIntegrityViolation()) {
            this.addDomainEvent(new MatchIntegrityEvent(this.id, true, "PlayerId mismatch detected for match."));
        } else {
            this.addDomainEvent(new MatchIntegrityEvent(this.id, false, null));
        }
    }

    public boolean validatePlayers(UserId whitePlayerId, UserId blackPlayerId) {
        if (this.whitePlayerId == null || this.blackPlayerId == null) {
            return false;
        }
        return this.whitePlayerId.equals(whitePlayerId) && this.blackPlayerId.equals(blackPlayerId);
    }

    public void timeout() {
        if (this.status != MatchStatus.IN_PROGRESS) {
            throw new IllegalStateException("Match is not in progress");
        }
        this.result = MatchResult.draw();
        this.status = MatchStatus.ABORTED;
        this.endedAt = Instant.now();

        this.addDomainEvent(new MatchFinishedEvent(this.id,
                this.result,
                this.startedAt,
                this.endedAt,
                this.whitePlayerId,
                this.blackPlayerId
        ));
    }
}