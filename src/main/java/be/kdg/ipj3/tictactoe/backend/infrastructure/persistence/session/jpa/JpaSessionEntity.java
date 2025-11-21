package be.kdg.ipj3.tictactoe.backend.infrastructure.persistence.session.jpa;

import be.kdg.ipj3.tictactoe.backend.domain.UserId;
import be.kdg.ipj3.tictactoe.backend.domain.session.Session;
import be.kdg.ipj3.tictactoe.backend.domain.session.SessionId;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.util.UUID;

@Entity
@Table(name = "sessions")
public class JpaSessionEntity {
    @Id
    private UUID id;

    @Column(nullable = false)
    private UUID userId;

    protected JpaSessionEntity() {} // for JPA

    public JpaSessionEntity(UUID id, UUID userId) {
        this.id = id;
        this.userId = userId;
    }

    public static JpaSessionEntity fromDomain(Session session){
        return new JpaSessionEntity(session.getId().id(), session.getUserId().id());
    }

    public static Session toDomain(JpaSessionEntity jpaSessionEntity){
        return new Session(
                new SessionId(jpaSessionEntity.id),
                new UserId(jpaSessionEntity.userId)
        );
    }

}
