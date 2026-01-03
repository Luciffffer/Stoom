package be.kdg.ipj3.platform.backend.user.cosmetic.domain.usercosmetic;

import be.kdg.ipj3.platform.backend.user.cosmetic.domain.cosmetic.CosmeticId;
import be.kdg.ipj3.platform.backend.user.api.UserId;

import java.time.LocalDateTime;

public class UserCosmetic {
    private final UserCosmeticId id;
    private final CosmeticId cosmeticId;
    private final UserId userId;
    private final LocalDateTime purchasedAt;
    private final int tokensPaid;
    private boolean active;

    public UserCosmetic(boolean active, CosmeticId cosmeticId, UserCosmeticId id, LocalDateTime purchasedAt, int tokensPaid, UserId userId) {
        this.active = active;
        this.cosmeticId = cosmeticId;
        this.id = id;
        this.purchasedAt = purchasedAt;
        if (tokensPaid < 0) {
            throw new IllegalArgumentException("Token paid price cannot be negative");
        }
        this.tokensPaid = tokensPaid;
        this.userId = userId;
    }


    public static UserCosmetic Create(CosmeticId cosmeticId, UserId userId, int tokensPaid) {
        return new UserCosmetic(false, cosmeticId, UserCosmeticId.create(), LocalDateTime.now(), tokensPaid, userId);
    }

    public void updateActive(boolean active) {
        this.active = active;
    }

    public boolean isActive() {return active;}

    public CosmeticId getCosmeticId() {return cosmeticId;}


    public UserCosmeticId getId() {return id;}

    public LocalDateTime getPurchasedAt() {return purchasedAt;}

    public int getTokensPaid() {return tokensPaid;}

    public UserId getUserId() {return userId; }
}
