package be.kdg.ipj3.chess.backend.domain.match;

import be.kdg.ipj3.chess.backend.domain.EntityRepository;
import be.kdg.ipj3.chess.backend.domain.user.UserId;

import java.util.List;
import java.util.Optional;

public interface MatchRepository extends EntityRepository<Match, MatchId> {
    Optional<Match> findActiveMatchByUserId(UserId userId);
    Long countMatchesByUserId(UserId userId);
}
