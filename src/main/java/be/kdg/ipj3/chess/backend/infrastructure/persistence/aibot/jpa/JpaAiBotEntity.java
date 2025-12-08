package be.kdg.ipj3.chess.backend.infrastructure.persistence.aibot.jpa;

import be.kdg.ipj3.chess.backend.domain.aibot.AiBot;
import be.kdg.ipj3.chess.backend.domain.aibot.AiBotId;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "aibots")
public class JpaAiBotEntity {

    @Id
    private String id;

    @Column(unique = true, nullable = false)
    private String difficultyLevel;

    @Column(nullable = false)
    private String iconPath;

    @Column(name = "\"order\"")
    private int order;

    protected JpaAiBotEntity() { } // For JPA

    public JpaAiBotEntity(
            final String id,
            final String difficultyLevel,
            final String iconPath,
            final int order
    ) {
        this.id = id;
        this.difficultyLevel = difficultyLevel;
        this.iconPath = iconPath;
        this.order = order;
    }

    // Mapping methods

    public static JpaAiBotEntity fromDomain(AiBot aiBot) {
        return new JpaAiBotEntity(
                aiBot.id().toString(),
                aiBot.difficultyLevel(),
                aiBot.iconPath(),
                aiBot.order()
        );
    }

    public AiBot toDomain() {
        return new AiBot(
                new AiBotId(this.id),
                this.difficultyLevel,
                this.iconPath,
                this.order
        );
    }

}
