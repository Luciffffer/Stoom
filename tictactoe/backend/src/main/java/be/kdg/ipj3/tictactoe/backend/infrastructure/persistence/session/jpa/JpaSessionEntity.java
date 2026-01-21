package be.kdg.ipj3.tictactoe.backend.infrastructure.persistence.session.jpa;

import be.kdg.ipj3.tictactoe.backend.domain.UserId;
import be.kdg.ipj3.tictactoe.backend.domain.match.Symbol;
import be.kdg.ipj3.tictactoe.backend.domain.session.Session;
import be.kdg.ipj3.tictactoe.backend.domain.session.SessionId;
import jakarta.persistence.*;

import java.util.UUID;

@Entity
@Table(name = "sessions")
public class JpaSessionEntity {
    @Id
    private UUID id;

    @Column(nullable = false)
    private UUID userId;

    @Column(nullable = false)
    private String username;

    @Enumerated(value = EnumType.STRING)
    @Column(nullable = true)
    private Symbol symbol;

    protected JpaSessionEntity() {} // for JPA

    public JpaSessionEntity(UUID id, UUID userId, String username, Symbol symbol) {
        this.id = id;
        this.userId = userId;
        this.username = username;
        this.symbol = symbol;
    }

    public static JpaSessionEntity fromDomain(Session session){
        return new JpaSessionEntity(session.getId().id(), session.getUserId().id(), session.getUsername(), session.getSymbol());
    }

    public static Session toDomain(JpaSessionEntity jpaSessionEntity){
        return new Session(
                new SessionId(jpaSessionEntity.id),
                new UserId(jpaSessionEntity.userId),
                jpaSessionEntity.username,
                jpaSessionEntity.symbol
        );
    }

}
