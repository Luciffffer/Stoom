package be.kdg.ipj3.platform.backend.user.cosmetic.infrastructure.cosmetic.jpa;
import be.kdg.ipj3.platform.backend.user.cosmetic.domain.cosmetic.Cosmetic;
import be.kdg.ipj3.platform.backend.user.cosmetic.domain.cosmetic.CosmeticId;
import be.kdg.ipj3.platform.backend.user.cosmetic.domain.cosmetic.CosmeticType;
import jakarta.persistence.*;

import java.util.UUID;

@Entity
@Table(name = "cosmetics")
public class JpaCosmeticEntity {

    @Id
    private UUID id;

    @Column(nullable = false)
    private String name;

    @Column(nullable = false, length = 1000)
    private String description;

    @Column(nullable = false, length = 500)
    private String imageUrl;

    @Column(nullable = false, length = 500)
    private String previewImageUrl;

    @Column(nullable = false)
    private int tokenPrice;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private CosmeticType cosmeticType;

    protected JpaCosmeticEntity() {
        // Required by JPA
    }

    public JpaCosmeticEntity(
            UUID id,
            String name,
            String description,
            String imageUrl,
            String previewImageUrl,
            int tokenPrice,
            CosmeticType cosmeticType
    ) {
        this.id = id;
        this.name = name;
        this.description = description;
        this.imageUrl = imageUrl;
        this.previewImageUrl = previewImageUrl;
        this.tokenPrice = tokenPrice;
        this.cosmeticType = cosmeticType;
    }

    public static JpaCosmeticEntity fromDomain(Cosmetic cosmetic) {
        return new JpaCosmeticEntity(
                cosmetic.getCosmeticId().id(),
                cosmetic.getName(),
                cosmetic.getDescription(),
                cosmetic.getImageUrl(),
                cosmetic.getPreviewImageUrl(),
                cosmetic.getTokenPrice(),
                cosmetic.getCosmeticType()
        );
    }

    public Cosmetic toDomain() {
        return new Cosmetic(
                new CosmeticId(id),
                cosmeticType,
                description,
                imageUrl,
                name,
                previewImageUrl,
                tokenPrice
        );
    }
}