package be.kdg.ipj3.platform.backend.user.profile.infrastructure.persistence.jpa;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.UUID;

public interface JpaUserRepository extends JpaRepository<JpaUserEntity, UUID> {

    @Query("SELECT u FROM JpaUserEntity u WHERE LOWER(u.username) LIKE LOWER(CONCAT('%', :query, '%')) AND u.id != :excludeId")
    List<JpaUserEntity> searchByUsername(@Param("query") String query, @Param("excludeId") UUID excludeId);
}
