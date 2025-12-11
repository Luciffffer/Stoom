package be.kdg.ipj3.platform.backend.game.gameregistry.api.game;

import be.kdg.ipj3.platform.backend.game.common.domain.UserId;
import be.kdg.ipj3.platform.backend.game.gameregistry.application.achievement.AchievementService;
import be.kdg.ipj3.platform.backend.game.gameregistry.application.achievement.UserAchievementDto;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/achievements")
public class AchievementRestController {

    private final AchievementService achievementService;

    public AchievementRestController(AchievementService achievementService) {
        this.achievementService = achievementService;
    }

    @GetMapping("/users/{userId}")
    public ResponseEntity<List<UserAchievementDto>> getUserAchievements(
            @PathVariable UUID userId
    ) {
        List<UserAchievementDto> userAchievements = achievementService.getAchievementAssignmentsOfUser(new UserId(userId));
        return ResponseEntity.ok(userAchievements);
    }
}
