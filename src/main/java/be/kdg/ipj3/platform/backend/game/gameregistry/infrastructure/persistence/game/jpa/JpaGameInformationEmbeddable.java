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

    @Column(nullable = false)
    private String publisher;

    protected JpaGameInformationEmbeddable() { } // For JPA

    public JpaGameInformationEmbeddable(
            final String title,
            final String description,
            final String publisher
    ) {
        this.title = title;
        this.description = description;
        this.publisher = publisher;
    }

    public GameInformation toDomain() {
        return new GameInformation(
                this.title,
                this.description,
                this.publisher
        );
    }

    public static JpaGameInformationEmbeddable fromDomain(GameInformation information) {
        return new JpaGameInformationEmbeddable(
                information.title(),
                information.description(),
                information.publisher()
        );
    }

}
