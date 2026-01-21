package be.kdg.ipj3.chess.backend.infrastructure.persistence.match.jpa;

import be.kdg.ipj3.chess.backend.domain.match.player.Player;
import be.kdg.ipj3.chess.backend.domain.match.player.PlayerType;
import be.kdg.ipj3.chess.backend.domain.user.UserId;
import jakarta.persistence.*;

import java.time.Duration;
import java.util.UUID;

@Entity
@Table(name = "match_players")
public class JpaHumanPlayerEntity {

    @EmbeddedId
    private JpaHumanPlayerId id;

    @Column(nullable = false)
    private Duration timeRemaining;

    private Integer startingElo;
    private Integer eloDelta;

    @ManyToOne
    @MapsId("matchId")
    @JoinColumn(name = "match_id")
    private JpaMatchEntity match;

    @Column(nullable = false)
    @Enumerated(EnumType.STRING)
    private PlayerColor color;

    protected JpaHumanPlayerEntity() {} // Required by JPA

    public JpaHumanPlayerEntity(
            final UUID userId,
            final Duration timeRemaining,
            final Integer startingElo,
            final Integer eloDelta,
            final PlayerColor color
    ) {
        this.id = new JpaHumanPlayerId(userId);
        this.timeRemaining = timeRemaining;
        this.startingElo = startingElo;
        this.eloDelta = eloDelta;
        this.color = color;
    }

    // Setters

    public void setMatch(final JpaMatchEntity match) {
        this.match = match;
        this.id.setMatchId(match.getId());
    }

    // Getters

    public PlayerColor getColor() {
        return color;
    }

    // Mapping methods

    public static JpaHumanPlayerEntity fromDomain(Player player, PlayerColor color) {
        return new JpaHumanPlayerEntity(
                player.getUserId().value(),
                player.getTimeRemaining(),
                player.getStartingElo(),
                player.getEloDelta(),
                color
        );
    }

    public Player toDomain() {
        return new Player(
                PlayerType.HUMAN,
                new UserId(this.id.getUserId()),
                null,
                this.timeRemaining,
                this.startingElo,
                this.eloDelta
        );
    }

}
