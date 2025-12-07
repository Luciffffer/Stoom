package be.kdg.ipj3.chess.backend.infrastructure.persistence.achievement;

import be.kdg.ipj3.chess.backend.domain.achievement.Achievement;
import be.kdg.ipj3.chess.backend.domain.achievement.AchievementId;
import be.kdg.ipj3.chess.backend.domain.achievement.AchievementRepository;
import be.kdg.ipj3.chess.backend.infrastructure.persistence.achievement.jpa.JpaAchievementEntity;
import be.kdg.ipj3.chess.backend.infrastructure.persistence.achievement.jpa.JpaAchievementRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public class DbAchievementRepository implements AchievementRepository {

    private static final Logger log = LoggerFactory.getLogger(DbAchievementRepository.class);
    private final JpaAchievementRepository achievements;

    public DbAchievementRepository(JpaAchievementRepository achievements) {
        this.achievements = achievements;
    }

    // SELECT

    @Override
    public Optional<Achievement> findById(AchievementId id) {
        log.debug("Finding achievement by id: {}", id);
        return achievements.findById(id.value())
                .map(JpaAchievementEntity::toDomain);
    }

    @Override
    public List<Achievement> findAll() {
        log.debug("Finding all achievements");
        return achievements.findAll()
                .stream()
                .map(JpaAchievementEntity::toDomain)
                .toList();
    }

    @Override
    public long count() {
        log.debug("Counting all achievements");
        return achievements.count();
    }

    // INSERT / UPDATE

    @Override
    public void save(Achievement achievement) {
        log.debug("Saving achievement with id: {}", achievement.getId().value());
        achievements.save(JpaAchievementEntity.fromDomain(achievement));
    }

    // DELETE

    @Override
    public void delete(Achievement achievement) {
        log.debug("Deleting achievement with id: {}", achievement.getId().value());
        achievements.delete(JpaAchievementEntity.fromDomain(achievement));
    }

}
