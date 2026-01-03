package be.kdg.ipj3.platform.backend.lobby.lobby.api;

import be.kdg.ipj3.platform.backend.common.api.security.AuthenticatedUserProvider;
import be.kdg.ipj3.platform.backend.common.domain.exception.NotFoundException;
import be.kdg.ipj3.platform.backend.lobby.lobby.api.dto.AddAiPlayerRequest;
import be.kdg.ipj3.platform.backend.lobby.lobby.api.dto.CreateInvitationRequest;
import be.kdg.ipj3.platform.backend.lobby.lobby.api.dto.CreateLobbyDto;
import be.kdg.ipj3.platform.backend.lobby.lobby.api.dto.LobbyDto;
import be.kdg.ipj3.platform.backend.lobby.lobby.api.dto.ReadyStatusRequestDto;
import be.kdg.ipj3.platform.backend.lobby.lobby.application.LobbyService;
import be.kdg.ipj3.platform.backend.lobby.lobby.application.LobbyWithPlayerProjectionData;
import be.kdg.ipj3.platform.backend.lobby.lobby.domain.game.GameId;
import be.kdg.ipj3.platform.backend.lobby.lobby.domain.lobby.player.PlayerId;
import be.kdg.ipj3.platform.backend.user.internalapi.UserCosmeticApi;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/lobbies")
public class LobbyController {
    private final LobbyService lobbyService;
    private final AuthenticatedUserProvider authenticatedUserProvider;
    private final UserCosmeticApi userCosmeticApi;

    public LobbyController(LobbyService lobbyService, AuthenticatedUserProvider authenticatedUserProvider, UserCosmeticApi userCosmeticApi) {
        this.lobbyService = lobbyService;
        this.authenticatedUserProvider = authenticatedUserProvider;
        this.userCosmeticApi = userCosmeticApi;
    }

    @PostMapping
    public ResponseEntity<LobbyDto> createLobby(@Valid @RequestBody final CreateLobbyDto dto) {
        final GameId gameId = new GameId(dto.gameId());
        final PlayerId playerId = new PlayerId(authenticatedUserProvider.getUserId());

        final LobbyWithPlayerProjectionData lobbyWithPlayerProjectionData =
                lobbyService.createLobby(gameId, dto.type(), playerId);

        return ResponseEntity.ok(LobbyDto.fromLobbyEnrichedWithPlayerProjections(
                lobbyWithPlayerProjectionData.lobby(),
                lobbyWithPlayerProjectionData.playerProjections(),
                userCosmeticApi));
    }

    @GetMapping("/current/game/{gameId}")
    public ResponseEntity<LobbyDto> getLobby(
            @PathVariable final String gameId) {
        final PlayerId playerId = new PlayerId(authenticatedUserProvider.getUserId());
        try {
            LobbyWithPlayerProjectionData lobbyWithPlayerProjectionData =
                    lobbyService.getActiveLobbyWithPlayerProjections(playerId, new GameId(gameId));

            return ResponseEntity.ok(LobbyDto.fromLobbyEnrichedWithPlayerProjections(
                    lobbyWithPlayerProjectionData.lobby(),
                    lobbyWithPlayerProjectionData.playerProjections(),
                    userCosmeticApi));

        } catch (NotFoundException e) {
            return ResponseEntity.ok(null);
        }

    }

    @GetMapping("/last/game/{gameId}")
    public ResponseEntity<LobbyDto> getLastLobby(
            @PathVariable final String gameId) {
        final PlayerId playerId = new PlayerId(authenticatedUserProvider.getUserId());

        LobbyWithPlayerProjectionData lobbyWithPlayerProjectionData =
                lobbyService.getLastLobbyByPlayerIdAndGameIdWithProjections(playerId, new GameId(gameId));

        return ResponseEntity.ok(LobbyDto.fromLobbyEnrichedWithPlayerProjections(
                lobbyWithPlayerProjectionData.lobby(),
                lobbyWithPlayerProjectionData.playerProjections(),
                userCosmeticApi));
    }

    @PatchMapping("/current/game/{gameId}/leave")
    public ResponseEntity<Void> leaveLobby(@PathVariable String gameId) {
        final PlayerId playerId = new PlayerId(authenticatedUserProvider.getUserId());

        lobbyService.leaveActiveLobby(playerId, new GameId(gameId));
        return ResponseEntity.noContent().build();
    }

//    @PatchMapping("/current/start")
//    public ResponseEntity<LobbyDto> requestStart() {
//        final PlayerId playerId = new PlayerId(authenticatedUserProvider.getUserId());
//
//        final LobbyWithPlayerProjectionData lobbyWithPlayerProjectionData = lobbyService.requestStart(playerId);
//
//        return ResponseEntity.ok(LobbyDto.fromLobbyEnrichedWithPlayerProjections(
//                lobbyWithPlayerProjectionData.lobby(),
//                lobbyWithPlayerProjectionData.playerProjections()));
//    }

    @PostMapping("/current/game/{gameId}/ai-player")
    public ResponseEntity<LobbyDto> addAiPlayer(@Valid @RequestBody AddAiPlayerRequest request, @PathVariable String gameId) {
        final PlayerId playerId = new PlayerId(authenticatedUserProvider.getUserId());

        final LobbyWithPlayerProjectionData lobbyWithPlayerProjectionData = lobbyService.addAiPlayer(playerId, new GameId(gameId), request.aiTypeId());

        return ResponseEntity.ok(LobbyDto.fromLobbyEnrichedWithPlayerProjections(
                lobbyWithPlayerProjectionData.lobby(),
                lobbyWithPlayerProjectionData.playerProjections(),
                userCosmeticApi));
    }

    @PostMapping("/join-by-code")
    public ResponseEntity<LobbyDto> joinLobby(@RequestParam String inviteCode) {
        final PlayerId playerId = new PlayerId(authenticatedUserProvider.getUserId());

        final LobbyWithPlayerProjectionData lobbyWithPlayerProjectionData = lobbyService.addPlayerByInviteCode(inviteCode, playerId);

        return ResponseEntity.ok(LobbyDto.fromLobbyEnrichedWithPlayerProjections(
                lobbyWithPlayerProjectionData.lobby(),
                lobbyWithPlayerProjectionData.playerProjections(),
                userCosmeticApi));
    }

    @PatchMapping("/current/game/{gameId}/ready")
    public ResponseEntity<LobbyDto> updatePlayerReadyStatus(@RequestBody ReadyStatusRequestDto request, @PathVariable String gameId) {
        final PlayerId playerId = new PlayerId(authenticatedUserProvider.getUserId());

        final LobbyWithPlayerProjectionData lobbyWithPlayerProjectionData = lobbyService.updatePlayerReadyStatus(playerId, new GameId(gameId), request.isReady());

        return ResponseEntity.ok(LobbyDto.fromLobbyEnrichedWithPlayerProjections(
                lobbyWithPlayerProjectionData.lobby(),
                lobbyWithPlayerProjectionData.playerProjections(),
                userCosmeticApi));
    }

    @PostMapping("/current/game/{gameId}/invitations")
    public ResponseEntity<Void> createInvitation(
            @Valid @RequestBody CreateInvitationRequest request,
            @PathVariable String gameId) {
        final PlayerId playerId = new PlayerId(authenticatedUserProvider.getUserId());

        lobbyService.sendInvitation(
                playerId,
                new GameId(gameId),
                new be.kdg.ipj3.platform.backend.user.internalapi.UserId(request.friendId()));

        return ResponseEntity.status(201).build();
    }
}