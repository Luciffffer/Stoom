package be.kdg.ipj3.tictactoe.backend.domain.session;

import be.kdg.ipj3.tictactoe.backend.domain.UserId;
import be.kdg.ipj3.tictactoe.backend.domain.match.MatchId;

import java.util.List;
import java.util.Optional;

public interface SessionRepository {
    void save(Session session);

    void saveAll(List<Session> sessions);

    Optional<Session> findById(SessionId sessionId);

    Optional<Session> findByUserIdAndMatchId(UserId userId, MatchId matchId);
}
