package be.kdg.ipj3.platform.backend.game.gameregistry.api.game;

import be.kdg.ipj3.platform.backend.common.infrastructure.files.PublicFileManager;
import be.kdg.ipj3.platform.backend.game.gameregistry.api.game.dto.GameDto;
import be.kdg.ipj3.platform.backend.game.gameregistry.api.game.dto.GameRegistrationRequest;
import be.kdg.ipj3.platform.backend.game.gameregistry.application.game.GameRegistryService;
import be.kdg.ipj3.platform.backend.game.gameregistry.domain.game.GameId;
import be.kdg.ipj3.platform.backend.common.infrastructure.idempotency.IdempotencyStore;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/games")
public class GameRestController {

    private final GameRegistryService games;
    private final IdempotencyStore idempotencyStore;
    private final ObjectMapper objectMapper;
    private final PublicFileManager publicFileManager;

    private static final Logger log = LoggerFactory.getLogger(GameRestController.class);

    public GameRestController(
            GameRegistryService games,
            IdempotencyStore idempotencyStore,
            ObjectMapper objectMapper,
            PublicFileManager publicFileManager
    ) {
        this.games = games;
        this.idempotencyStore = idempotencyStore;
        this.objectMapper = objectMapper;
        this.publicFileManager = publicFileManager;
    }

    @PostMapping("/register")
    @PreAuthorize("hasRole('game')")
    public ResponseEntity<String> registerGame(
            @Valid @RequestBody GameRegistrationRequest gameRegistrationRequest
    ) throws Exception {
        String key = "game:idempotency:" + gameRegistrationRequest.gameId() + ":" + gameRegistrationRequest.version();

        var cached = idempotencyStore.get(key);
        if (cached.isPresent()) {
            log.info("Idempotent response served for key: {}", key);
            return ResponseEntity
                    .status(HttpStatus.CREATED)
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(cached.get());
        }

        var game = games.register(gameRegistrationRequest);
        String json = objectMapper.writeValueAsString(GameDto.fromDomain(game, publicFileManager));

        idempotencyStore.put(key, json);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .contentType(MediaType.APPLICATION_JSON)
                .body(json);
    }

    @GetMapping
    public ResponseEntity<List<GameDto>> getAllGames() {
        return ResponseEntity.ok(games.getAll()
                .stream()
                .map(game -> GameDto.fromDomain(game, publicFileManager))
                .toList());
    }

    @GetMapping("/{gameId}")
    public ResponseEntity<GameDto> getGame(
            @PathVariable String gameId
    ) {
        return ResponseEntity.ok(GameDto.fromDomain(games.getById(new GameId(gameId)), publicFileManager));
    }

}
