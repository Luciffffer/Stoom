package be.kdg.ipj3.platform.backend.lobby.lobby.api;

import be.kdg.ipj3.platform.backend.common.api.security.AuthenticatedUserProvider;
import be.kdg.ipj3.platform.backend.common.domain.exception.NotFoundException;
import be.kdg.ipj3.platform.backend.lobby.lobby.api.dto.AddAiPlayerRequest;
import be.kdg.ipj3.platform.backend.lobby.lobby.api.dto.CreateLobbyDto;
import be.kdg.ipj3.platform.backend.lobby.lobby.api.dto.LobbyDto;
import be.kdg.ipj3.platform.backend.lobby.lobby.api.dto.ReadyStatusRequestDto;
import be.kdg.ipj3.platform.backend.lobby.lobby.application.LobbyService;
import be.kdg.ipj3.platform.backend.lobby.lobby.domain.game.GameId;
import be.kdg.ipj3.platform.backend.lobby.lobby.domain.lobby.Lobby;
import be.kdg.ipj3.platform.backend.lobby.lobby.domain.lobby.player.PlayerId;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/lobbies")
public class LobbyController {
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

        return ResponseEntity.ok(LobbyDto.from(lobby, playerId));
    }

    @GetMapping("/current/game/{gameId}")
    public ResponseEntity<LobbyDto> getLobby(
            @PathVariable final String gameId) {
        final PlayerId playerId = new PlayerId(authenticatedUserProvider.getUserId());

        try {
            Lobby lobby = lobbyService.getActiveLobby(playerId, new GameId(gameId));

            return ResponseEntity.ok(LobbyDto.from(lobby, playerId));

        } catch (NotFoundException e) {
            return ResponseEntity.ok(null);
        }
    }

    @GetMapping("/last/game/{gameId}")
    public ResponseEntity<LobbyDto> getLastLobby(
            @PathVariable final String gameId) {
        final PlayerId playerId = new PlayerId(authenticatedUserProvider.getUserId());

        Lobby lobby = lobbyService.getLastLobbyByPlayerIdAndGameId(playerId, new GameId(gameId));

        return ResponseEntity.ok(LobbyDto.from(lobby, playerId));
    }

    @PatchMapping("/current/leave")
    public ResponseEntity<Void> leaveLobby() {
        final PlayerId playerId = new PlayerId(authenticatedUserProvider.getUserId());

        lobbyService.leaveLobby(playerId);
        return ResponseEntity.noContent().build();
    }

    @PatchMapping("/current/start")
    public ResponseEntity<LobbyDto> requestStart() {
        final PlayerId playerId = new PlayerId(authenticatedUserProvider.getUserId());

        final Lobby lobby = lobbyService.requestStart(playerId);

        return ResponseEntity.ok(LobbyDto.from(lobby, playerId));
    }

    @PostMapping("/current/ai-player")
    public ResponseEntity<LobbyDto> addAiPlayer(@Valid @RequestBody AddAiPlayerRequest request) {
        final PlayerId playerId = new PlayerId(authenticatedUserProvider.getUserId());

        final Lobby lobby = lobbyService.addAiPlayer(playerId, request.difficulty());

        return ResponseEntity.ok(LobbyDto.from(lobby, playerId));
    }

    @PostMapping("/join-by-code")
    public ResponseEntity<LobbyDto> joinLobby(@RequestParam String inviteCode) {
        final PlayerId playerId = new PlayerId(authenticatedUserProvider.getUserId());

        final Lobby lobby = lobbyService.joinLobbyByInviteCode(inviteCode, playerId);

        return ResponseEntity.ok(LobbyDto.from(lobby, playerId));
    }

    @PatchMapping("/current/ready")
    public ResponseEntity<LobbyDto> updatePlayerReadyStatus(@RequestBody ReadyStatusRequestDto request) {
        final PlayerId playerId = new PlayerId(authenticatedUserProvider.getUserId());

        final Lobby lobby = lobbyService.updatePlayerReadyStatus(playerId, request.isReady());

        return ResponseEntity.ok(LobbyDto.from(lobby, playerId));
    }
}