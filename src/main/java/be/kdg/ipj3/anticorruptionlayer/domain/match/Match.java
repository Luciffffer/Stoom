package be.kdg.ipj3.anticorruptionlayer.domain.match;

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
    private Instant endedAt;

    public Match(
            final MatchId id,
            final MatchStatus status,
            final MatchResult result,
            final Instant startedAt,
            final Instant endedAt,
            final List<UserId> players,
            final UserId whitePlayerId,
            final UserId blackPlayerId
    ) {
        this.id = id;
        this.status = status;
        this.result = result;
        this.startedAt = startedAt;
        this.endedAt = endedAt;
        this.players = players;
        this.whitePlayerId = whitePlayerId;
        this.blackPlayerId = blackPlayerId;
    }


    public static Match start(MatchId matchId, List<UserId> users) {
        var match = new Match(
                matchId,
                MatchStatus.IN_PROGRESS,
                null,
                Instant.now(),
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

    public Instant getEndedAt() {
        return endedAt;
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
}