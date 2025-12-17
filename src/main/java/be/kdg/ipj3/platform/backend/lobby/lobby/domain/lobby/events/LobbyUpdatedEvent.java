package be.kdg.ipj3.platform.backend.lobby.lobby.domain.lobby.events;

import be.kdg.ipj3.platform.backend.common.domain.DomainEvent;
import be.kdg.ipj3.platform.backend.lobby.lobby.domain.lobby.LobbyId;

public class LobbyUpdatedEvent extends DomainEvent {

    private final LobbyId lobbyId;

    public LobbyUpdatedEvent(
            final LobbyId lobbyId
    ) {
        super();
        this.lobbyId = lobbyId;
    }

    public LobbyId getLobbyId() {
        return lobbyId;
    }
}
