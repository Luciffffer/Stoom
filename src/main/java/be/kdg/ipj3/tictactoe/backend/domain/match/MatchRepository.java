package be.kdg.ipj3.tictactoe.backend.domain.match;

import java.util.Optional;

public interface MatchRepository {
    void save(Match match);
    Optional<Match> findById(MatchId id);
}
