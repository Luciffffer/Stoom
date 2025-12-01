package be.kdg.ipj3.platform.backend.lobby.lobby.application;

import be.kdg.ipj3.platform.backend.game.api.events.MatchCreatedModuleEvent;
import be.kdg.ipj3.platform.backend.game.api.events.MatchErrorModuleEvent;
import be.kdg.ipj3.platform.backend.lobby.lobby.domain.lobby.LobbyId;
import be.kdg.ipj3.platform.backend.lobby.lobby.domain.lobby.LobbyRepository;
import be.kdg.ipj3.platform.backend.lobby.lobby.domain.lobby.player.PlayerId;
import be.kdg.ipj3.platform.backend.lobby.lobby.domain.session.SessionId;
import org.springframework.modulith.events.ApplicationModuleListener;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.stream.Collectors;

@Service
public class LobbyMatchCompletionService {

    private final LobbyRepository lobbyRepository;

    public LobbyMatchCompletionService(LobbyRepository lobbyRepository) {
        this.lobbyRepository = lobbyRepository;
    }

    @ApplicationModuleListener
    public void onMatchCreated(MatchCreatedModuleEvent event) {
        var lobbyOptional = lobbyRepository.findById(new LobbyId(event.lobbyId()));

        if (lobbyOptional.isEmpty()) {
            // Lobby not found, possibly already removed do nothing
            return;
        }

        // update lobby
        var lobby = lobbyOptional.get();

        lobby.start(new HashMap<>(
                event.userSessions().stream()
                        .collect(
                                Collectors.toMap(
                                        e -> new PlayerId(e.userId()),
                                        e -> new SessionId(e.sessionId())
                                )
                        )
        ));

        lobbyRepository.save(lobby);
    }

    @ApplicationModuleListener
    public void onMatchError(MatchErrorModuleEvent event) {
        // on match error, something unrecoverable happened during match creation
        // Easiest solution is deleting the lobby so players can start over
        var lobbyOptional = lobbyRepository.findById(new LobbyId(event.lobbyId()));

        if (lobbyOptional.isEmpty()) {
            // Lobby not found, possibly already removed do nothing
            return;
        }

        lobbyRepository.delete(lobbyOptional.get());
    }

}
