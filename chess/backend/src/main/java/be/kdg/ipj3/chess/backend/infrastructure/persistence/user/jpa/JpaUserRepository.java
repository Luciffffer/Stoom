package be.kdg.ipj3.chess.backend.infrastructure.persistence.user.jpa;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.UUID;

public interface JpaUserRepository extends JpaRepository<JpaUserEntity, UUID> {

    @Query("SELECT u FROM JpaUserEntity u ORDER BY u.elo DESC LIMIT :limit OFFSET :offset")
    List<JpaUserEntity> findTopByEloDesc(
            @Param("limit") long limit,
            @Param("offset") long offset
    );

    @Query("SELECT COUNT(u) + 1 FROM JpaUserEntity u " +
            "WHERE u.elo > (SELECT u2.elo FROM JpaUserEntity u2 WHERE u2.id = :userId)")
    long findRank(@Param("userId") UUID userId);

}
