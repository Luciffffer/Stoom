package be.kdg.ipj3.tictactoe.backend.infrastructure.persistence.match;

import java.util.List;
import java.util.Optional;
import be.kdg.ipj3.tictactoe.backend.domain.match.Match;
import be.kdg.ipj3.tictactoe.backend.domain.match.MatchId;
import be.kdg.ipj3.tictactoe.backend.domain.match.MatchRepository;
import be.kdg.ipj3.tictactoe.backend.domain.session.Session;
import be.kdg.ipj3.tictactoe.backend.domain.session.SessionId;
import be.kdg.ipj3.tictactoe.backend.infrastructure.persistence.match.jpa.JpaMatchEntity;
import be.kdg.ipj3.tictactoe.backend.infrastructure.persistence.match.jpa.JpaMatchRepository;
import be.kdg.ipj3.tictactoe.backend.infrastructure.persistence.session.jpa.JpaSessionEntity;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public class DbMatchRepository implements MatchRepository {

    private final JpaMatchRepository jpaMatchRepository;

    public DbMatchRepository(JpaMatchRepository jpaMatchRepository) {
        this.jpaMatchRepository = jpaMatchRepository;
    }

    @Override
    public void save(Match match) {
        JpaMatchEntity jpaMatchEntity = JpaMatchEntity.fromDomain(match);
        this.jpaMatchRepository.save(jpaMatchEntity);
    }

    @Override
    public Optional<Match> findById(MatchId id) {
        Optional<JpaMatchEntity> ent = this.jpaMatchRepository.findById(id.id());
        return ent.map(JpaMatchEntity::toDomain);
    }

    @Override
    public Optional<Match> findBySessionId(SessionId sessionId) {
        return jpaMatchRepository
                .findBySessionIdsContaining(sessionId.id())
                .map(JpaMatchEntity::toDomain);
    }

    @Override
    public List<Match> findByIsOverFalse() {
        return jpaMatchRepository
                .findByIsOverFalse()
                .stream()
                .map(JpaMatchEntity::toDomain)
                .toList();
    }

}
