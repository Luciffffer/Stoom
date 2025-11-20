package be.kdg.ipj3.platform.backend.game.gameregistry.api.game;

import be.kdg.ipj3.platform.backend.game.gameregistry.api.game.dto.GameRegistrationRequest;
import be.kdg.ipj3.platform.backend.game.gameregistry.application.game.GameRegistryService;
import be.kdg.ipj3.platform.backend.game.gameregistry.domain.game.GameId;
import be.kdg.ipj3.platform.backend.game.gameregistry.domain.gameinstance.GameInstance;
import jakarta.annotation.security.PermitAll;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/games")
public class GameRestController {

    private final GameRegistryService games;

    public GameRestController(GameRegistryService games) {
        this.games = games;
    }

    @PostMapping("/register")
    public ResponseEntity<String> registerGame(
            @Valid @RequestBody GameRegistrationRequest gameRegistrationRequest
    ) {
        return games.register(gameRegistrationRequest) != null
                ? ResponseEntity.ok("Game registered successfully.")
                : ResponseEntity.status(500).body("Failed to register game.");
    }

    @GetMapping("/{gameId}/instances")
    public ResponseEntity<List<GameInstance>> getGameInstances(
            @PathVariable String gameId
    ) {
        var instances = games.getAllInstancesForGame(new GameId(gameId));
        return ResponseEntity.ok(instances);
    }

}
