package be.kdg.ipj3.platform.backend.user.cosmetic.api;

import be.kdg.ipj3.platform.backend.user.cosmetic.application.CosmeticService;
import be.kdg.ipj3.platform.backend.user.cosmetic.domain.Cosmetic.Cosmetic;
import be.kdg.ipj3.platform.backend.user.cosmetic.domain.Cosmetic.CosmeticType;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/cosmetics")
public class CosmeticRestController {

    private final CosmeticService cosmeticService;

    public CosmeticRestController(CosmeticService cosmeticService) {
        this.cosmeticService = cosmeticService;
    }

    /*/api/cosmetics?type=AVATAR */
    @GetMapping
    public List<CosmeticDto> getAllCosmetics(
            @RequestParam(value = "type", required = false) CosmeticType type
    ) {
        List<Cosmetic> cosmetics =
                (type == null)
                ? cosmeticService.getAllCosmetics()
                : cosmeticService.getCosmeticsByType(type);

        return cosmetics.stream()
                        .map(CosmeticDto::fromDomain)
                        .toList();

    }
}