package be.kdg.ipj3.tictactoe.backend.infrastructure.persistence.aibot.jpa;

import be.kdg.ipj3.tictactoe.backend.domain.aibot.AiBot;
import jakarta.persistence.*;

@Entity
@Table(name = "ai_bots")
public class JpaAiBotEntity {

    @Id
    private String id;

    @Column(nullable = false)
    private String difficultyLevel;

    @Column(nullable = true)
    private String iconUrl;

    @Column(nullable = false)
    private int displayOrder;

    protected JpaAiBotEntity() {
    }

    public JpaAiBotEntity(String id, String difficultyLevel, String iconUrl, int displayOrder) {
        this.id = id;
        this.difficultyLevel = difficultyLevel;
        this.iconUrl = iconUrl;
        this.displayOrder = displayOrder;
    }

    public static JpaAiBotEntity fromDomain(AiBot aiBot) {
        return new JpaAiBotEntity(
                aiBot.getId(),
                aiBot.getDifficultyLevel(),
                aiBot.getIconUrl(),
                aiBot.getDisplayOrder());
    }

    public static AiBot toDomain(JpaAiBotEntity entity) {
        return new AiBot(
                entity.id,
                entity.difficultyLevel,
                entity.iconUrl,
                entity.displayOrder);
    }

    public String getId() {
        return id;
    }

    public String getDifficultyLevel() {
        return difficultyLevel;
    }

    public String getIconUrl() {
        return iconUrl;
    }

    public int getDisplayOrder() {
        return displayOrder;
    }
}
