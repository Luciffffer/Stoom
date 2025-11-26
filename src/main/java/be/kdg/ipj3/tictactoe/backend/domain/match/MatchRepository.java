package be.kdg.ipj3.tictactoe.backend.domain.match;

import java.util.Optional;

import be.kdg.ipj3.tictactoe.backend.domain.session.SessionId;

public interface MatchRepository {
    void save(Match match);
    Optional<Match> findById(MatchId id);
    Optional<Match> findBySessionId(SessionId sessionId);
}
