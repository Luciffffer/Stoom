package be.kdg.ipj3.anticorruptionlayer.infrastructure.persistence.match.jpa;

import be.kdg.ipj3.anticorruptionlayer.domain.match.Match;
import be.kdg.ipj3.anticorruptionlayer.domain.match.MatchId;
import be.kdg.ipj3.anticorruptionlayer.domain.match.MatchStatus;
import be.kdg.ipj3.anticorruptionlayer.domain.match.UserId;
import jakarta.persistence.*;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Entity
@Table(name = "matches")
public class JpaMatchEntity {

    @Id
    private UUID id;

    // Players

    @ElementCollection
    @CollectionTable(name = "match_players", joinColumns = @JoinColumn(name = "match_id"))
    @Column(name = "player_id")
    private List<UUID> players = new ArrayList<>();

    @Column(name = "white_player_id")
    private UUID whitePlayerId;

    @Column(name = "black_player_id")
    private UUID blackPlayerId;

    // State

    @Enumerated(EnumType.STRING)
    private MatchStatus status;

    @Embedded
    private JpaMatchResultEmbeddable result;

    @Column(nullable = false)
    private Instant startedAt;

    @Column(nullable = false)
    private Instant lastActivityAt;

    @Column(nullable = true)
    private Instant endedAt;

    protected JpaMatchEntity() {
    } // For JPA

    public JpaMatchEntity(
            final UUID id,
            final MatchStatus status,
            final JpaMatchResultEmbeddable result,
            final Instant startedAt,
            final Instant lastActivityAt,
            final Instant endedAt,
            final UUID whitePlayerId,
            final UUID blackPlayerId
    ) {
        this.id = id;
        this.status = status;
        this.result = result;
        this.startedAt = startedAt;
        this.lastActivityAt = lastActivityAt;
        this.endedAt = endedAt;
        this.whitePlayerId = whitePlayerId;
        this.blackPlayerId = blackPlayerId;
    }

    // Setters
    public void setPlayers(List<UUID> players) {
        this.players = players;
    }

    // Getters

    public UUID getId() {
        return id;
    }

    // Mapping methods
    public static JpaMatchEntity fromDomain(Match match) {
        var entity = new JpaMatchEntity(
                match.getId().value(),
                match.getStatus(),
                match.getResult() != null ? JpaMatchResultEmbeddable.fromDomain(match.getResult()) : null,
                match.getStartedAt(),
                match.getLastActivityAt(),
                match.getEndedAt(),
                match.getWhitePlayerId() != null ? match.getWhitePlayerId().value() : null,
                match.getBlackPlayerId() != null ? match.getBlackPlayerId().value() : null
        );
        entity.setPlayers(match.getPlayers().stream().map(UserId::value).toList());
        return entity;
    }

    public Match toDomain() {
        return new Match(
                new MatchId(id),
                status,
                result != null ? result.toDomain() : null,
                startedAt,
                lastActivityAt,
                endedAt,
                players.stream().map(UserId::new).toList(),
                whitePlayerId != null ? new UserId(whitePlayerId) : null,
                blackPlayerId != null ? new UserId(blackPlayerId) : null
        );
    }
}
