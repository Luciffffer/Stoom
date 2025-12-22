package be.kdg.ipj3.tictactoe.backend.infrastructure.persistence.match.jpa;

import be.kdg.ipj3.tictactoe.backend.domain.UserId;
import be.kdg.ipj3.tictactoe.backend.domain.match.*;
import be.kdg.ipj3.tictactoe.backend.domain.session.SessionId;
import jakarta.persistence.*;
import org.jmolecules.ddd.annotation.AggregateRoot;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Entity
@Table(name = "matches")
public class JpaMatchEntity extends be.kdg.ipj3.tictactoe.backend.domain.common.AggregateRoot {
    @Id
    private UUID id;

    @OneToOne(cascade = CascadeType.ALL,
            orphanRemoval = true,
            fetch = FetchType.LAZY)
    private JpaBoardEntity board;

    @Enumerated(value = EnumType.STRING)
    @Column(nullable = false)
    private MatchType matchType;

    @Enumerated(value = EnumType.STRING)
    @Column(nullable = true)
    private Symbol aiSymbol;

    @Column(nullable = true)
    private UUID currentPlayer;

    @Column(nullable = true)
    private LocalDateTime turnStartedAt;

    @Column(nullable = true)
    private LocalDateTime turnEndsAt;

    @Column(nullable = true)
    private UUID winner;

    @Column(nullable = false)
    private boolean isOver;

    @Column(nullable = false)
    private boolean isDraw;

    @Column(nullable = true)
    private String aiDifficulty;

    @Column(nullable = true)
    private LocalDateTime matchStartedAt;

    @ElementCollection(fetch = FetchType.EAGER)
    @CollectionTable(name = "match_sessions", joinColumns = @JoinColumn(name = "match_id"))
    @Column(name = "session_id", columnDefinition = "uuid")
    private List<UUID> sessionIds = new ArrayList<>();

    protected JpaMatchEntity() {} // for JPA

    private JpaMatchEntity(
            UUID id,
            MatchType matchType,
            JpaBoardEntity board,
            Symbol aiSymbol,
            String aiDifficulty,
            SessionId currentPlayerId,
            LocalDateTime turnStartedAt,
            LocalDateTime turnEndsAt,
            List<UUID> sessionIds,
            SessionId winner,
            boolean isOver,
            boolean isDraw,
            LocalDateTime matchStartedAt
    ) {
        this.id = id;
        this.matchType = matchType;
        this.board = board;
        this.aiSymbol = aiSymbol;
        this.aiDifficulty = aiDifficulty;
        this.currentPlayer = currentPlayerId != null ? currentPlayerId.id() : null;
        this.turnStartedAt = turnStartedAt;
        this.turnEndsAt = turnEndsAt;

        this.sessionIds.addAll(sessionIds);
        this.winner = winner != null ? winner.id() : null;
        this.isOver = isOver;
        this.isDraw = isDraw;
        this.matchStartedAt = matchStartedAt;
    }

    public static JpaMatchEntity fromDomain(Match match) {
        JpaBoardEntity jpaBoard = JpaBoardEntity.fromDomain(match.getBoard());

        return new JpaMatchEntity(
                match.getId().id(),
                match.getMatchType(),
                jpaBoard,
                match.getAiSymbol(),
                match.getAiDifficulty(),
                match.getCurrentPlayer() != null ? match.getCurrentPlayer() : null,
                match.getTurnStartedAt(),
                match.getTurnEndsAt(),
                match.getSessionIds().stream().map(SessionId::id).toList(),
                match.getWinner(),
                match.getIsOver(),
                match.getIsDraw(),
                match.getMatchStartedAt()
        );
    }

    public Match toDomain() {
        Board board = this.board.toDomain();

        return new Match(
                new MatchId(this.id),
                board,
                this.matchType,
                this.aiSymbol,
                this.aiDifficulty,
                this.currentPlayer != null ? new SessionId(this.currentPlayer) : null,
                this.turnStartedAt,
                this.turnEndsAt,
                this.sessionIds.stream().map(SessionId::new).toList(),
                this.winner != null ? new SessionId(this.winner) : null,
                this.isOver,
                this.isDraw,
                this.matchStartedAt
        );
    }

    public UUID getId() { return id; }
    public JpaBoardEntity getBoard() { return board; }
    public MatchType getMatchType() { return matchType; }
    public List<UUID> getSessionIds() { return sessionIds; }
}
