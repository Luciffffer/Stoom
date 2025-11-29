package be.kdg.ipj3.platform.backend.game.gameregistry.infrastructure.persistence.game.jpa;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;

import java.util.List;

public interface JpaGameRepository extends
        JpaRepository<JpaGameEntity, String>,
        JpaSpecificationExecutor<JpaGameEntity> {
    @Query("SELECT DISTINCT c FROM JpaGameEntity g JOIN g.information.categories c")
    List<String> findAllDistinctCategories();

    @Query("SELECT g FROM JpaGameEntity g JOIN g.information.categories c WHERE c = :category")
    List<JpaGameEntity> findAllByCategory(String category);

    @Query("SELECT g.id FROM JpaGameEntity g")
    List<String> findAllGameIds();
}