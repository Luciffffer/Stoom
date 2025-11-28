package be.kdg.ipj3.platform.backend.lobby.lobby.api;

import be.kdg.ipj3.platform.backend.common.api.security.AuthenticatedUserProvider;
import be.kdg.ipj3.platform.backend.lobby.lobby.api.dto.CreateLobbyDto;
import be.kdg.ipj3.platform.backend.lobby.lobby.api.dto.LobbyDto;
import be.kdg.ipj3.platform.backend.lobby.lobby.application.LobbyService;
import be.kdg.ipj3.platform.backend.lobby.lobby.domain.GameId;
import be.kdg.ipj3.platform.backend.lobby.lobby.domain.Lobby;
import be.kdg.ipj3.platform.backend.lobby.lobby.domain.PlayerId;
import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/lobbies")
public class LobbyController {
    private static final Logger log = LoggerFactory.getLogger(LobbyController.class);
    private final LobbyService lobbyService;
    private final AuthenticatedUserProvider authenticatedUserProvider;

    public LobbyController(LobbyService lobbyService, AuthenticatedUserProvider authenticatedUserProvider) {
        this.lobbyService = lobbyService;
        this.authenticatedUserProvider = authenticatedUserProvider;
    }

    @PostMapping
    public ResponseEntity<LobbyDto> createLobby(@Valid @RequestBody final CreateLobbyDto dto) {

        final GameId gameId = new GameId(dto.gameId());
        final PlayerId playerId = new PlayerId(authenticatedUserProvider.getUserId());

        final Lobby lobby = lobbyService.createLobby(gameId, dto.type(), playerId);

        return ResponseEntity.ok(LobbyDto.from(lobby));
    }

    @GetMapping
    public ResponseEntity<LobbyDto> getLobby() {
        final PlayerId playerId = new PlayerId(authenticatedUserProvider.getUserId());

        final Lobby lobby = lobbyService.getLobbyByPlayerId(playerId);

        return ResponseEntity.ok(LobbyDto.from(lobby));
    }

    @PatchMapping("/leave")
    public ResponseEntity<Void> leaveLobby() {
        final PlayerId playerId = new PlayerId(authenticatedUserProvider.getUserId());

        lobbyService.leaveLobby(playerId);
        return ResponseEntity.noContent().build();
    }
}
