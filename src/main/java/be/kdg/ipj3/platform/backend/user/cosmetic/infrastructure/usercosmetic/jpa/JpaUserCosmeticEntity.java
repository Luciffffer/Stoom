package be.kdg.ipj3.platform.backend.user.cosmetic.infrastructure.usercosmetic.jpa;

import be.kdg.ipj3.platform.backend.user.cosmetic.domain.cosmetic.CosmeticId;
import be.kdg.ipj3.platform.backend.user.cosmetic.domain.usercosmetic.UserCosmetic;
import be.kdg.ipj3.platform.backend.user.cosmetic.domain.usercosmetic.UserCosmeticId;
import be.kdg.ipj3.platform.backend.user.internalapi.UserId;
import jakarta.persistence.*;

import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "user_cosmetics")
public class JpaUserCosmeticEntity {
    @Id
    private UUID id;

    @Column(nullable = false)
    private UUID cosmeticId;

    @Column(nullable = false)
    private UUID userId;

    @Column(nullable = false)
    private LocalDateTime purchasedAt;

    @Column(nullable = false)
    private int tokensPaid;

    @Column(nullable = false)
    private boolean active;

    protected JpaUserCosmeticEntity() {
        // Required by JPA
    }

    public JpaUserCosmeticEntity(UUID id, UUID cosmeticId, UUID userId, LocalDateTime purchasedAt, int tokensPaid, boolean active) {
        this.id = id;
        this.cosmeticId = cosmeticId;
        this.userId = userId;
        this.purchasedAt = purchasedAt;
        this.tokensPaid = tokensPaid;
        this.active = active;
    }

    public static JpaUserCosmeticEntity fromDomain(UserCosmetic userCosmetic) {
        return new JpaUserCosmeticEntity(
                userCosmetic.getId().id(),
                userCosmetic.getCosmeticId().id(),
                userCosmetic.getUserId().id(),
                userCosmetic.getPurchasedAt(),
                userCosmetic.getTokensPaid(),
                userCosmetic.isActive()
        );
    }

    public UserCosmetic toDomain() {
        return new UserCosmetic(
                active,
                new CosmeticId(cosmeticId),
                new UserCosmeticId(id),
                purchasedAt,
                tokensPaid,
                new UserId(userId)
        );
    }

    public UUID getId() { return id; }
}
