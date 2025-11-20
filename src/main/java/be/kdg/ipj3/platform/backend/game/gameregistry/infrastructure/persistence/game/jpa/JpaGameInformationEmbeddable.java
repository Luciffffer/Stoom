package be.kdg.ipj3.platform.backend.game.gameregistry.infrastructure.persistence.game.jpa;

import be.kdg.ipj3.platform.backend.game.gameregistry.domain.game.GameInformation;
import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;

@Embeddable
public class JpaGameInformationEmbeddable {

    @Column(nullable = false)
    private String title;

    @Column(nullable = false)
    private String description;

    protected JpaGameInformationEmbeddable() { } // For JPA

    public JpaGameInformationEmbeddable(
            final String title,
            final String description
    ) {
        this.title = title;
        this.description = description;
    }

    public GameInformation toDomain() {
        return new GameInformation(
                this.title,
                this.description
        );
    }

    public static JpaGameInformationEmbeddable fromDomain(GameInformation information) {
        return new JpaGameInformationEmbeddable(
                information.title(),
                information.description()
        );
    }

}
