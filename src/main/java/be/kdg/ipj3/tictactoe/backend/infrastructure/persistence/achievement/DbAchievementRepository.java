package be.kdg.ipj3.tictactoe.backend.infrastructure.persistence.achievement;

import be.kdg.ipj3.tictactoe.backend.domain.achievement.Achievement;
import be.kdg.ipj3.tictactoe.backend.domain.achievement.AchievementRepository;
import be.kdg.ipj3.tictactoe.backend.domain.session.Session;
import be.kdg.ipj3.tictactoe.backend.domain.session.SessionId;
import be.kdg.ipj3.tictactoe.backend.domain.session.SessionRepository;
import be.kdg.ipj3.tictactoe.backend.infrastructure.persistence.achievement.jpa.JpaAchievementEntity;
import be.kdg.ipj3.tictactoe.backend.infrastructure.persistence.achievement.jpa.JpaAchievementRepository;
import be.kdg.ipj3.tictactoe.backend.infrastructure.persistence.session.jpa.JpaSessionEntity;
import be.kdg.ipj3.tictactoe.backend.infrastructure.persistence.session.jpa.JpaSessionRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Repository
public class DbAchievementRepository implements AchievementRepository {

    private final JpaAchievementRepository jpaAchievementRepository;

    public DbAchievementRepository(JpaAchievementRepository jpaAchievementRepository) {
        this.jpaAchievementRepository = jpaAchievementRepository;
    }

    @Override
    public List<Achievement> findAll() {
        return this.jpaAchievementRepository.findAll().stream().map(JpaAchievementEntity::toDomain).toList();
    }

    @Override
    public Optional<Achievement> findById(String achievementId) {
        return this.jpaAchievementRepository.findById(achievementId)
                .map(JpaAchievementEntity::toDomain);
    }

    @Override
    public void save(Achievement achievement) {
        JpaAchievementEntity entity = JpaAchievementEntity.fromDomain(achievement);
        this.jpaAchievementRepository.save(entity);
    }

    @Override
    public void saveAll(List<Achievement> achievements) {
        List<JpaAchievementEntity> entities = achievements.stream()
                .map(JpaAchievementEntity::fromDomain)
                .toList();

        this.jpaAchievementRepository.saveAll(entities);
    }
}
