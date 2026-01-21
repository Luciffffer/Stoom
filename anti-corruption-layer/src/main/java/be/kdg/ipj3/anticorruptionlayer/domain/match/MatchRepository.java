package be.kdg.ipj3.anticorruptionlayer.domain.match;


import be.kdg.ipj3.anticorruptionlayer.domain.EntityRepository;
import com.fasterxml.jackson.databind.introspect.AnnotationCollector;

import java.util.List;
import java.util.Optional;

public interface MatchRepository extends EntityRepository<Match, MatchId> {
    Optional<Match> findActiveMatchByUserId(UserId userId);
    List<Match> findAllByStatus(MatchStatus status);
}
