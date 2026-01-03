package be.kdg.ipj3.platform.backend.lobby.lobby.domain.lobby.events;

import be.kdg.ipj3.platform.backend.common.domain.DomainEvent;
import be.kdg.ipj3.platform.backend.lobby.lobby.domain.game.GameId;
import be.kdg.ipj3.platform.backend.lobby.lobby.domain.lobby.LobbyId;

import java.util.UUID;

public class FriendInvitedToLobbyEvent extends DomainEvent {

    private final UUID inviterId;
    private final String inviterUsername;
    private final UUID invitedUserId;
    private final LobbyId lobbyId;
    private final GameId gameId;
    private final String inviteCode;

    public FriendInvitedToLobbyEvent(
            final UUID inviterId,
            final String inviterUsername,
            final UUID invitedUserId,
            final LobbyId lobbyId,
            final GameId gameId,
            final String inviteCode) {
        super();
        this.inviterId = inviterId;
        this.inviterUsername = inviterUsername;
        this.invitedUserId = invitedUserId;
        this.lobbyId = lobbyId;
        this.gameId = gameId;
        this.inviteCode = inviteCode;
    }

    public UUID getInviterId() {
        return inviterId;
    }

    public String getInviterUsername() {
        return inviterUsername;
    }

    public UUID getInvitedUserId() {
        return invitedUserId;
    }

    public LobbyId getLobbyId() {
        return lobbyId;
    }

    public GameId getGameId() {
        return gameId;
    }

    public String getInviteCode() {
        return inviteCode;
    }
}
