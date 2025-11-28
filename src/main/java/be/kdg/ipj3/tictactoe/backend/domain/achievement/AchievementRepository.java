package be.kdg.ipj3.tictactoe.backend.domain.achievement;

import java.util.List;
import java.util.Optional;

public interface AchievementRepository {
    List<Achievement> findAll();

}
