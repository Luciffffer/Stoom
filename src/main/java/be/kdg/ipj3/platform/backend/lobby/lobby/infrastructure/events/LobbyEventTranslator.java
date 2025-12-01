package be.kdg.ipj3.platform.backend.lobby.lobby.infrastructure.events;

import be.kdg.ipj3.platform.backend.lobby.api.events.MatchRequestModuleEvent;
import be.kdg.ipj3.platform.backend.lobby.lobby.domain.lobby.events.GameStartedEvent;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

@Component
public class LobbyEventTranslator {

    private final ApplicationEventPublisher eventPublisher;

    public LobbyEventTranslator(ApplicationEventPublisher eventPublisher) {
        this.eventPublisher = eventPublisher;
    }

    @EventListener
    public void translateGameStarted(GameStartedEvent event) {
        eventPublisher.publishEvent(MatchRequestModuleEvent.from(event));
    }

}
