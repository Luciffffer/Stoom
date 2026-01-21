package be.kdg.ipj3.chess.backend.infrastructure.persistence.match;

import be.kdg.ipj3.chess.backend.domain.match.Match;
import be.kdg.ipj3.chess.backend.domain.match.MatchId;
import be.kdg.ipj3.chess.backend.domain.match.MatchRepository;
import be.kdg.ipj3.chess.backend.domain.user.UserId;
import be.kdg.ipj3.chess.backend.infrastructure.persistence.match.jpa.JpaMatchEntity;
import be.kdg.ipj3.chess.backend.infrastructure.persistence.match.jpa.JpaMatchRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public class DbMatchRepository implements MatchRepository {

    private static final Logger log = LoggerFactory.getLogger(DbMatchRepository.class);
    private final JpaMatchRepository matches;

    public DbMatchRepository(JpaMatchRepository matches) {
        this.matches = matches;
    }

    // SELECT

    @Override
    public Optional<Match> findById(MatchId matchId) {
        log.debug("Finding match by id {}", matchId.value());
        return matches.findById(matchId.value())
                .map(JpaMatchEntity::toDomain);
    }

    @Override
    public Optional<Match> findActiveMatchByUserId(UserId userId) {
        log.debug("Finding active match for player id {}", userId);
        return matches.findActiveMatchByUserId(userId.value())
                .map(JpaMatchEntity::toDomain);
    }

    @Override
    public List<Match> findAll() {
        log.debug("Finding all matches");
        return matches.findAll().stream()
                .map(JpaMatchEntity::toDomain)
                .toList();
    }

    @Override
    public long count() {
        return matches.count();
    }

    @Override
    public Long countMatchesByUserId(UserId userId) {
        log.debug("Counting matches for player id {}", userId);
        return matches.countByUserId(userId.value());
    }

    // INSERT & UPDATE

    @Override
    public void save(Match entity) {
        log.debug("Saving match with id {}", entity.getId().value());
        matches.save(JpaMatchEntity.fromDomain(entity));
    }

    @Override
    public void delete(Match entity) {
        log.debug("Deleting match with id {}", entity.getId().value());
        matches.delete(JpaMatchEntity.fromDomain(entity));
    }
}
