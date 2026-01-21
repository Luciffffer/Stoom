package be.kdg.ipj3.tictactoe.backend.infrastructure.persistence.achievement.jpa;


import org.springframework.data.jpa.repository.JpaRepository;

public interface JpaAchievementRepository extends JpaRepository<JpaAchievementEntity, String> {

}
