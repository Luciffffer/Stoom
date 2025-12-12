package be.kdg.ipj3.tictactoe.backend.infrastructure.persistence.userstats;

import be.kdg.ipj3.tictactoe.backend.domain.UserId;
import be.kdg.ipj3.tictactoe.backend.domain.userstats.UserStats;
import be.kdg.ipj3.tictactoe.backend.domain.userstats.UserStatsRepository;
import be.kdg.ipj3.tictactoe.backend.infrastructure.persistence.userstats.jpa.JpaUserStatsEntity;
import be.kdg.ipj3.tictactoe.backend.infrastructure.persistence.userstats.jpa.JpaUserStatsRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public class DbUserStatsRepository implements UserStatsRepository {

    private final JpaUserStatsRepository jpaUserStatsRepository;

    public DbUserStatsRepository(JpaUserStatsRepository jpaUserStatsRepository) {
        this.jpaUserStatsRepository = jpaUserStatsRepository;
    }

    @Override
    public Optional<UserStats> findByUserId(UserId userId) {
        return jpaUserStatsRepository.findById(userId.id())
                .map(JpaUserStatsEntity::toDomain);
    }

    @Override
    public void save(UserStats userStats) {
        JpaUserStatsEntity entity = JpaUserStatsEntity.fromDomain(userStats);
        jpaUserStatsRepository.save(entity);
    }
}
