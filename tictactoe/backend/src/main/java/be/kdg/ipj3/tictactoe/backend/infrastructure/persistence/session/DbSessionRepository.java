package be.kdg.ipj3.tictactoe.backend.infrastructure.persistence.session;

import be.kdg.ipj3.tictactoe.backend.domain.UserId;
import be.kdg.ipj3.tictactoe.backend.domain.match.Match;
import be.kdg.ipj3.tictactoe.backend.domain.match.MatchId;
import be.kdg.ipj3.tictactoe.backend.domain.match.MatchRepository;
import be.kdg.ipj3.tictactoe.backend.domain.session.Session;
import be.kdg.ipj3.tictactoe.backend.domain.session.SessionId;
import be.kdg.ipj3.tictactoe.backend.domain.session.SessionRepository;
import be.kdg.ipj3.tictactoe.backend.infrastructure.persistence.match.jpa.JpaMatchRepository;
import be.kdg.ipj3.tictactoe.backend.infrastructure.persistence.session.jpa.JpaSessionEntity;
import be.kdg.ipj3.tictactoe.backend.infrastructure.persistence.session.jpa.JpaSessionRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Repository
public class DbSessionRepository implements SessionRepository {

    private final JpaSessionRepository jpaSessionRepository;

    public DbSessionRepository(JpaSessionRepository jpaSessionRepository) {
        this.jpaSessionRepository = jpaSessionRepository;
    }

    @Override
    public void save(Session session) {
        JpaSessionEntity jpaSessionEntity = JpaSessionEntity.fromDomain(session);
        this.jpaSessionRepository.save(jpaSessionEntity);
    }

    @Override
    public void saveAll(List<Session> sessions) {
        List<JpaSessionEntity> entities = sessions.stream()
                .map(JpaSessionEntity::fromDomain)
                .collect(Collectors.toList());
        jpaSessionRepository.saveAll(entities);
    }

    @Override
    public Optional<Session> findById(SessionId sessionId) {
        return this.jpaSessionRepository.findById(sessionId.id())
                .map(JpaSessionEntity::toDomain);
    }

    @Override
    public Optional<Session> findByUserIdAndMatchId(UserId userId, MatchId matchId) {
        return this.jpaSessionRepository.findSessionByUserIdAndMatchId(
                userId.id(),
                matchId.id()
        ).map(JpaSessionEntity::toDomain);
    }
}
