package be.kdg.ipj3.tictactoe.backend.domain.match;

import be.kdg.ipj3.tictactoe.backend.domain.session.SessionId;

import java.util.Optional;

public interface MatchRepository {
    void save(Match match);
    Optional<Match> findBySessionId(SessionId sessionId);
}
