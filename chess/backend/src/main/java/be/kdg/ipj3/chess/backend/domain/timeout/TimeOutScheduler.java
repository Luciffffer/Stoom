package be.kdg.ipj3.chess.backend.domain.timeout;

import be.kdg.ipj3.chess.backend.domain.match.MatchId;

public interface TimeOutScheduler {
    void schedule(TimeOut timeOut);
    void cancel(MatchId matchId);
}
