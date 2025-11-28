package be.kdg.ipj3.tictactoe.backend.domain.achievement;

import be.kdg.ipj3.tictactoe.backend.domain.match.Match;
import be.kdg.ipj3.tictactoe.backend.domain.match.MatchId;

import java.util.List;
import java.util.Optional;

public interface AchievementRepository {
    List<Achievement> findAll();
    Optional<Achievement> findById(String id);
    void save(Achievement achievement);
    void saveAll(List<Achievement> achievements);


}
