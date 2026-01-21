package be.kdg.ipj3.tictactoe.backend.infrastructure.persistence.session.jpa;

import be.kdg.ipj3.tictactoe.backend.domain.UserId;
import be.kdg.ipj3.tictactoe.backend.domain.match.MatchId;
import be.kdg.ipj3.tictactoe.backend.infrastructure.persistence.match.jpa.JpaMatchEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.Optional;
import java.util.UUID;

public interface JpaSessionRepository extends JpaRepository<JpaSessionEntity, UUID> {

    @Query("""
            SELECT s FROM JpaSessionEntity s, JpaMatchEntity m
            JOIN m.sessionIds sid
            WHERE s.userId = :userId AND m.id = :matchId AND sid = s.id
           """)
    Optional<JpaSessionEntity> findSessionByUserIdAndMatchId(UUID userId, UUID matchId);

}
