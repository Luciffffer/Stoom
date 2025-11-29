package be.kdg.ipj3.platform.backend.game.gameregistry.infrastructure.persistence.achievement.jpa;

import be.kdg.ipj3.platform.backend.game.gameregistry.infrastructure.persistence.game.jpa.JpaGameEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;

import java.util.List;

public interface JpaAchievementAssignmentRepository extends JpaRepository<JpaAchievementAssignmentEntity, JpaAchievementAssignmentEntityId> {


}
