package be.kdg.ipj3.platform.backend.game.gameregistry.infrastructure.persistence.game.jpa;

import be.kdg.ipj3.platform.backend.game.common.domain.Money;
import be.kdg.ipj3.platform.backend.game.gameregistry.domain.game.Category;
import be.kdg.ipj3.platform.backend.game.gameregistry.domain.game.GameInformation;
import jakarta.persistence.*;

import java.math.BigDecimal;
import java.util.Set;
import java.util.stream.Collectors;

@Embeddable
public class JpaGameInformationEmbeddable {

    @Column(nullable = false)
    private String title;

    @Column(nullable = false, length = 1000)
    private String description;

    @Column(nullable = false)
    private String publisher;

    @Column(nullable = false)
    private int playerCount;

    @Embedded
    private JpaGameImageAssetsEmbeddable imageAssets;

    @Column(nullable = false)
    private BigDecimal price;

    @Column(length = 1000)
    private String rulesDocumentId;

    @ElementCollection(fetch = FetchType.EAGER)
    @CollectionTable(
            name = "game_categories",
            joinColumns = @JoinColumn(name = "game_id")
    )
    @Column(name = "category", nullable = false)
    private Set<String> categories;

    protected JpaGameInformationEmbeddable() { } // For JPA

    public JpaGameInformationEmbeddable(
            final String title,
            final String description,
            final String publisher,
            final int playerCount,
            final JpaGameImageAssetsEmbeddable imageAssets,
            final Set<String> categories,
            final BigDecimal price,
            final String rulesDocumentId
    ) {
        this.title = title;
        this.description = description;
        this.publisher = publisher;
        this.playerCount = playerCount;
        this.imageAssets = imageAssets;
        this.categories = categories;
        this.price = price;
        this.rulesDocumentId = rulesDocumentId;
    }

    public GameInformation toDomain() {
        return new GameInformation(
                this.title,
                this.description,
                this.publisher,
                this.playerCount,
                this.imageAssets.toDomain(),
                this.categories.stream()
                        .map(Category::new)
                        .collect(Collectors.toSet()),
                new Money(this.price),
                this.rulesDocumentId
        );
    }

    public static JpaGameInformationEmbeddable fromDomain(GameInformation information) {
        return new JpaGameInformationEmbeddable(
                information.title(),
                information.description(),
                information.publisher(),
                information.playerCount(),
                JpaGameImageAssetsEmbeddable.fromDomain(information.imageAssets()),
                information.categories().stream()
                        .map(Category::name)
                        .collect(Collectors.toSet()),
                information.price().amount(),
                information.rulesDocumentId()
        );
    }

}
