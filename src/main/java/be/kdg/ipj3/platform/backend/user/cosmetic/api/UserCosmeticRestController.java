package be.kdg.ipj3.platform.backend.user.cosmetic.api;

import be.kdg.ipj3.platform.backend.common.api.security.AuthenticatedUserProvider;
import be.kdg.ipj3.platform.backend.user.cosmetic.application.UserCosmeticService;
import be.kdg.ipj3.platform.backend.user.cosmetic.domain.cosmetic.CosmeticId;
import be.kdg.ipj3.platform.backend.user.cosmetic.domain.usercosmetic.UserCosmetic;
import be.kdg.ipj3.platform.backend.user.cosmetic.domain.cosmetic.CosmeticType;
import be.kdg.ipj3.platform.backend.user.internalapi.UserId;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/users/{userId}")
public class UserCosmeticRestController {

    private final UserCosmeticService userCosmeticService;
    private final AuthenticatedUserProvider authenticatedUserProvider;

    public UserCosmeticRestController(UserCosmeticService userCosmeticService,
                                      AuthenticatedUserProvider authenticatedUserProvider) {
        this.userCosmeticService = userCosmeticService;
        this.authenticatedUserProvider = authenticatedUserProvider;
    }

    /* GET /api/users/{userId}/user-cosmetics?type=AVATAR */
    @GetMapping("/user-cosmetics")
    public List<UserCosmeticDto> getUserCosmetics(
            @PathVariable("userId") UUID userIdParam,
            @RequestParam(value = "type", required = false) CosmeticType type
    ) {
        UserId authenticatedUserId = new UserId(authenticatedUserProvider.getUserId());
        UserId requestedUserId = new UserId(userIdParam);

        // Only allow access if user is requesting their own cosmetics
        if (!authenticatedUserId.equals(requestedUserId)) {
            throw new RuntimeException("You are not allowed to access another user's cosmetics.");
        }

        List<UserCosmetic> userCosmetics = (type == null)
                ? userCosmeticService.getUserCosmetics(requestedUserId)
                : userCosmeticService.getUserCosmeticsByType(requestedUserId, type);

        return userCosmetics.stream()
                .map(UserCosmeticDto::fromDomain)
                .toList();
    }

    @PostMapping("/user-cosmetics/{cosmeticId}")
    public UserCosmeticDto purchaseCosmetic(
            @PathVariable("userId") UUID userIdParam,
            @PathVariable("cosmeticId") UUID cosmeticIdParam
    ) {
        UserId authenticatedUserId = new UserId(authenticatedUserProvider.getUserId());
        UserId requestedUserId = new UserId(userIdParam);

        // Only allow access if user is requesting their own cosmetics
        if (!authenticatedUserId.equals(requestedUserId)) {
            throw new RuntimeException("You are not allowed to purchase cosmetics for another user.");
        }

        UserCosmetic userCosmetic = userCosmeticService.purchaseCosmetic(
                requestedUserId,
                new CosmeticId(cosmeticIdParam)
        );

        return UserCosmeticDto.fromDomain(userCosmetic);
    }
}