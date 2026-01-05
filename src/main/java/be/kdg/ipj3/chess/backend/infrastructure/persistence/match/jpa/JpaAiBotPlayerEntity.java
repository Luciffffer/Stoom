package be.kdg.ipj3.chess.backend.infrastructure.persistence.match.jpa;

import be.kdg.ipj3.chess.backend.domain.aibot.AiBotId;
import be.kdg.ipj3.chess.backend.domain.match.player.Player;
import be.kdg.ipj3.chess.backend.domain.match.player.PlayerType;
import jakarta.persistence.*;

// Separate table in case more data needs to be stored around AI behavior in a match

@Entity
@Table(name = "ai_bot_players")
public class JpaAiBotPlayerEntity {

    @EmbeddedId
    private JpaAiBotPlayerId id;

    @Column(nullable = false)
    @Enumerated(EnumType.STRING)
    private PlayerColor color;

    @ManyToOne
    @MapsId("matchId")
    @JoinColumn(name = "match_id")
    private JpaMatchEntity match;

    protected JpaAiBotPlayerEntity() { } // For JPA

    public JpaAiBotPlayerEntity(
            final String aiBotId,
            final PlayerColor color
    ) {
        this.id = new JpaAiBotPlayerId(aiBotId);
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

    public static JpaAiBotPlayerEntity fromDomain(
            final Player player,
            final PlayerColor color
    ) {
        return new JpaAiBotPlayerEntity(
                player.getAiBotId().value(),
                color
        );
    }

    public Player toDomain() {
        return new Player(
                PlayerType.AI_BOT,
                null,
                new AiBotId(this.id.getAiBotId()),
                null,
                null,
                null
        );
    }

}
