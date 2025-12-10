package be.kdg.ipj3.platform.backend.game.gameregistry.infrastructure.persistence.game.jpa;

import be.kdg.ipj3.platform.backend.game.gameregistry.domain.game.aibot.AiBot;
import be.kdg.ipj3.platform.backend.game.gameregistry.domain.game.aibot.AiBotId;
import jakarta.persistence.*;

@Entity
@Table(name = "ai_bots")
public class JpaAiBotEntity {

    @EmbeddedId
    private JpaAiBotEntityId id;

    @Column(nullable = false)
    private String difficultyLevel;

    @Column(nullable = false)
    private String iconPath;

    @Column(nullable = false)
    private int displayOrder;

    @ManyToOne
    @MapsId("gameId")
    private JpaGameEntity game;

    protected JpaAiBotEntity() {
    } // For JPA

    public JpaAiBotEntity(
            final String aiBotId,
            final String difficultyLevel,
            final String iconPath,
            final int displayOrder) {
        this.id = new JpaAiBotEntityId(aiBotId);
        this.difficultyLevel = difficultyLevel;
        this.iconPath = iconPath;
        this.displayOrder = displayOrder;
    }

    // Setters

    public void setGame(JpaGameEntity game) {
        this.game = game;
        this.id.setGameId(game.getId());
    }

    // Mapping methods

    public static JpaAiBotEntity fromDomain(AiBot aiBot) {
        return new JpaAiBotEntity(
                aiBot.id().value(),
                aiBot.difficultyLevel(),
                aiBot.iconPath(),
                aiBot.order());
    }

    public AiBot toDomain() {
        return new AiBot(
                new AiBotId(this.id.getAiBotId()),
                this.difficultyLevel,
                this.iconPath,
                this.displayOrder);
    }
}
