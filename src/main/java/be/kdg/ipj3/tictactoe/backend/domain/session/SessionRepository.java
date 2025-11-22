package be.kdg.ipj3.tictactoe.backend.domain.session;

import java.util.List;

public interface SessionRepository {
    void save(Session session);

    void saveAll(List<Session> sessions);
}
