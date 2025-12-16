package be.kdg.ipj3.platform.backend.lobby.lobby.domain.lobby.events;

import be.kdg.ipj3.platform.backend.common.domain.DomainEvent;
import be.kdg.ipj3.platform.backend.lobby.lobby.domain.lobby.LobbyId;

public class LobbyMergedEvent extends DomainEvent {

    private final LobbyId fromLobbyId;
    private final LobbyId targetLobbyId;

    public LobbyMergedEvent(
            final LobbyId fromLobbyId,
            final LobbyId targetLobbyId
    ) {
        super();
        this.fromLobbyId = fromLobbyId;
        this.targetLobbyId = targetLobbyId;
    }

    public LobbyId getFromLobbyId() {
        return fromLobbyId;
    }

    public LobbyId getTargetLobbyId() {
        return targetLobbyId;
    }
}