package be.kdg.ipj3.chess.backend.application.handlers;

import be.kdg.ipj3.chess.backend.api.socket.dto.MatchStateDto;
import be.kdg.ipj3.chess.backend.application.match.MatchQueryService;
import be.kdg.ipj3.chess.backend.domain.match.events.MatchFinishedEvent;
import be.kdg.ipj3.chess.backend.domain.match.events.MoveMadeEvent;
import be.kdg.ipj3.chess.backend.infrastructure.websocket.WebSocketMessagePublisher;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

@Component
public class MatchStateNotifier {

    private final MatchQueryService matchQueryService;
    private final WebSocketMessagePublisher publisher;

    public MatchStateNotifier(
            final MatchQueryService matchQueryService,
            final WebSocketMessagePublisher publisher
    ) {
        this.matchQueryService = matchQueryService;
        this.publisher = publisher;
    }

    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void handleMove(MoveMadeEvent event) {
        var matchState = matchQueryService.getMatchState(event.getMatchId());
        publisher.publish(
                "/topic/match." + event.getMatchId().value(),
                MatchStateDto.fromView(matchState)
        );
    }

    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void handleMatchFinished(MatchFinishedEvent event) {
        var matchState = matchQueryService.getMatchState(event.getMatchId());
        publisher.publish(
                "/topic/match." + event.getMatchId().value(),
                MatchStateDto.fromView(matchState)
        );
    }

}
