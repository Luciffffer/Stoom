package be.kdg.ipj3.platform.backend.user.cosmetic.api;

import be.kdg.ipj3.platform.backend.common.api.security.AuthenticatedUserProvider;
import be.kdg.ipj3.platform.backend.user.cosmetic.application.CosmeticDto;
import be.kdg.ipj3.platform.backend.user.cosmetic.application.CosmeticService;
import be.kdg.ipj3.platform.backend.user.cosmetic.domain.cosmetic.Cosmetic;
import be.kdg.ipj3.platform.backend.user.cosmetic.domain.cosmetic.CosmeticType;
import be.kdg.ipj3.platform.backend.user.internalapi.UserId;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/cosmetics")
public class CosmeticRestController {

    private final CosmeticService cosmeticService;
    private final AuthenticatedUserProvider authenticatedUserProvider;

    public CosmeticRestController(CosmeticService cosmeticService, AuthenticatedUserProvider authenticatedUserProvider) {
        this.cosmeticService = cosmeticService;
        this.authenticatedUserProvider = authenticatedUserProvider;
    }

    /*/api/cosmetics?type=AVATAR */
    @GetMapping
    public List<CosmeticDto> getAllCosmetics(
            @RequestParam(value = "type", required = false) CosmeticType type
    ) {
        UserId userId = new UserId(authenticatedUserProvider.getUserId());
        return cosmeticService.getAllCosmeticsWithOwnership(userId, type);
    }
}