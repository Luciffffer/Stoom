package be.kdg.ipj3.tictactoe.backend.infrastructure.persistence.match.jpa;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface JpaMatchRepository extends JpaRepository<JpaMatchEntity, UUID> {



    @Query("""
        SELECT m
        FROM JpaMatchEntity m
        WHERE :sessionId IN elements(m.sessionIds)
    """)
    Optional<JpaMatchEntity> findBySessionIdsContaining(@Param("sessionId") UUID sessionId);

    @Query("""
    SELECT m
    FROM JpaMatchEntity m
    WHERE m.isOver = false
""")
    List<JpaMatchEntity> findByIsOverFalse();

}
