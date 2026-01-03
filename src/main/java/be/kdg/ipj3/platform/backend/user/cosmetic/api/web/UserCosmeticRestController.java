package be.kdg.ipj3.platform.backend.user.cosmetic.api.web;

import be.kdg.ipj3.platform.backend.common.api.security.AuthenticatedUserProvider;
import be.kdg.ipj3.platform.backend.user.cosmetic.api.web.dtos.EquipCosmeticDto;
import be.kdg.ipj3.platform.backend.user.cosmetic.api.web.dtos.NewUserCosmeticDto;
import be.kdg.ipj3.platform.backend.user.cosmetic.api.web.dtos.UserCosmeticDto;
import be.kdg.ipj3.platform.backend.user.cosmetic.application.UserCosmeticService;
import be.kdg.ipj3.platform.backend.user.cosmetic.domain.cosmetic.CosmeticId;
import be.kdg.ipj3.platform.backend.user.cosmetic.domain.usercosmetic.UserCosmetic;
import be.kdg.ipj3.platform.backend.user.cosmetic.domain.cosmetic.CosmeticType;
import be.kdg.ipj3.platform.backend.user.api.UserId;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/users/{userId}/user-cosmetics")
public class UserCosmeticRestController {

    private final UserCosmeticService userCosmeticService;
    
    
    private final AuthenticatedUserProvider authenticatedUserProvider;

    public UserCosmeticRestController(UserCosmeticService userCosmeticService,
                                      AuthenticatedUserProvider authenticatedUserProvider) {
        this.userCosmeticService = userCosmeticService;
        this.authenticatedUserProvider = authenticatedUserProvider;
    }

    /* GET /api/users/{userId}/user-cosmetics?type=AVATAR */
    @GetMapping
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

    @PostMapping
    public UserCosmeticDto purchaseCosmetic(
            @PathVariable("userId") UUID userIdParam,
            @Valid @RequestBody NewUserCosmeticDto request
    ) {
        UserId authenticatedUserId = new UserId(authenticatedUserProvider.getUserId());
        UserId requestedUserId = new UserId(userIdParam);

        // Only allow access if user is requesting their own cosmetics
        if (!authenticatedUserId.id().equals(requestedUserId.id())) {
            throw new RuntimeException(
                    String.format(
                            "Access denied: authenticatedUserId=%s cannot purchase cosmetics for requestedUserId=%s",
                            authenticatedUserId.id(), requestedUserId.id()
                    )
            );
        }

        UserCosmetic userCosmetic = userCosmeticService.purchaseCosmetic(
                requestedUserId,
                new CosmeticId(request.cosmeticId())
        );

        return UserCosmeticDto.fromDomain(userCosmetic);
    }

    @PatchMapping("/{cosmeticId}")
    public UserCosmeticDto toggleCosmeticActive(
            @PathVariable("userId") UUID userIdParam,
            @PathVariable("cosmeticId") UUID cosmeticId,
            @RequestBody EquipCosmeticDto equipCosmeticDto
    ) {
        UserId authenticatedUserId = new UserId(authenticatedUserProvider.getUserId());
        UserId requestedUserId = new UserId(userIdParam);

        if (!authenticatedUserId.equals(requestedUserId)) {
            throw new RuntimeException("You are not allowed to modify another user's cosmetics.");
        }

        UserCosmetic userCosmetic = userCosmeticService.updateCosmeticActiveState(
                requestedUserId,
                new CosmeticId(cosmeticId),
                equipCosmeticDto.active()
        );

        return UserCosmeticDto.fromDomain(userCosmetic);
    }
}