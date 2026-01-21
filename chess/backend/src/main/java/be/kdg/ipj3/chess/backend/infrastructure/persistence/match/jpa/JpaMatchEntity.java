package be.kdg.ipj3.chess.backend.infrastructure.persistence.match.jpa;

import be.kdg.ipj3.chess.backend.domain.match.Match;
import be.kdg.ipj3.chess.backend.domain.match.MatchId;
import be.kdg.ipj3.chess.backend.domain.match.MatchStatus;
import be.kdg.ipj3.chess.backend.domain.match.MoveRecord;
import be.kdg.ipj3.chess.backend.domain.match.board.Board;
import be.kdg.ipj3.chess.backend.domain.match.player.Player;
import be.kdg.ipj3.chess.backend.infrastructure.persistence.match.BoardFenConverter;
import be.kdg.ipj3.chess.backend.infrastructure.persistence.match.MoveRecordListConverter;
import jakarta.persistence.*;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Entity
@Table(name = "matches")
public class JpaMatchEntity {

    @Id
    private UUID id;

    @Convert(converter = BoardFenConverter.class)
    private Board board;

    @Convert(converter = MoveRecordListConverter.class)
    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "move_history")
    private List<MoveRecord> moveHistory = new ArrayList<>();

    @ElementCollection(fetch = FetchType.EAGER)
    @CollectionTable(
            name = "match_repetition_history",
            joinColumns = @JoinColumn(name = "match_id")
    )
    @OrderColumn(name = "position_order")
    @Column(name = "position_hash", nullable = false)
    private List<Long> repetitionHistory = new ArrayList<>();

    // Players

    @OneToMany(mappedBy = "match", cascade = CascadeType.ALL, fetch = FetchType.EAGER)
    private List<JpaHumanPlayerEntity> humanPlayers;

    @OneToMany(mappedBy = "match", cascade = CascadeType.ALL, fetch = FetchType.EAGER)
    private List<JpaAiBotPlayerEntity> aiPlayers;

    // State

    @Enumerated(EnumType.STRING)
    private MatchStatus status;

    @Embedded
    private JpaMatchResultEmbeddable result;

    @Column(nullable = false)
    private Instant startedAt;

    @Column(nullable = true)
    private Instant lastMoveAt;

    @Column(nullable = true)
    private Instant endedAt;

    protected JpaMatchEntity() {} // For JPA

    public JpaMatchEntity(
        final UUID id,
        final Board board,
        final List<MoveRecord> moveHistory,
        final List<Long> repetitionHistory,
        final MatchStatus status,
        final JpaMatchResultEmbeddable result,
        final Instant startedAt,
        final Instant lastMoveAt,
        final Instant endedAt
    ) {
        this.id = id;
        this.board = board;
        this.moveHistory = moveHistory;
        this.repetitionHistory = repetitionHistory;
        this.status = status;
        this.result = result;
        this.startedAt = startedAt;
        this.lastMoveAt = lastMoveAt;
        this.endedAt = endedAt;
    }

    // Setters

    public void setHumanPlayers(final List<JpaHumanPlayerEntity> humanPlayers) {
        this.humanPlayers = humanPlayers;
        humanPlayers.forEach(humanPlayer -> humanPlayer.setMatch(this));
    }

    public void setAiPlayers(final List<JpaAiBotPlayerEntity> aiPlayers) {
        this.aiPlayers = aiPlayers;
        aiPlayers.forEach(aiPlayer -> aiPlayer.setMatch(this));
    }

//    public void setMoveHistory(final List<JpaMoveRecordEntity> moveHistory) {
//        if (this.moveHistory == null) {
//            this.moveHistory = new ArrayList<>();
//        }
//        this.moveHistory.clear();
//        this.moveHistory.addAll(moveHistory);
//        moveHistory.forEach(moveRecord -> moveRecord.setMatch(this));
//    }

    // Getters

    public UUID getId() {
        return id;
    }

    // Mapping methods

    public static JpaMatchEntity fromDomain(Match match) {
        var entity = new JpaMatchEntity(
            match.getId().value(),
            match.getBoard(),
            match.getMoveHistory(),
            match.getRepetitionHistory(),
            match.getStatus(),
            match.getResult() == null ? null : JpaMatchResultEmbeddable.fromDomain(match.getResult()),
            match.getStartedAt(),
            match.getLastMoveAt(),
            match.getEndedAt()
        );

        // Players

        var humanPlayers = new ArrayList<JpaHumanPlayerEntity>();
        var aiPlayers = new ArrayList<JpaAiBotPlayerEntity>();

        var whitePlayer = match.getWhitePlayer();

        if (whitePlayer.isHuman()) {
            humanPlayers.add(JpaHumanPlayerEntity.fromDomain(whitePlayer, PlayerColor.WHITE));
        } else {
            aiPlayers.add(JpaAiBotPlayerEntity.fromDomain(whitePlayer, PlayerColor.WHITE));
        }

        var blackPlayer = match.getBlackPlayer();

        if (blackPlayer.isHuman()) {
            humanPlayers.add(JpaHumanPlayerEntity.fromDomain(blackPlayer, PlayerColor.BLACK));
        } else {
            aiPlayers.add(JpaAiBotPlayerEntity.fromDomain(blackPlayer, PlayerColor.BLACK));
        }

        entity.setHumanPlayers(humanPlayers);
        entity.setAiPlayers(aiPlayers);

        // Move history

//        var moveHistory = match.getMoveHistory().stream()
//                .map(JpaMoveRecordEntity::fromDomain)
//                .collect(Collectors.toCollection(ArrayList::new));

//        entity.setMoveHistory(moveHistory);

        return entity;
    }

    public Match toDomain() {
        Player whitePlayer = null;
        Player blackPlayer = null;

        for (var humanPlayerEntity : humanPlayers) {
            if (humanPlayerEntity.getColor() == PlayerColor.WHITE) {
                whitePlayer = humanPlayerEntity.toDomain();
            } else {
                blackPlayer = humanPlayerEntity.toDomain();
            }
        }

        for (var aiPlayerEntity : aiPlayers) {
            if (aiPlayerEntity.getColor() == PlayerColor.WHITE) {
                whitePlayer = aiPlayerEntity.toDomain();
            } else {
                blackPlayer = aiPlayerEntity.toDomain();
            }
        }

        return new Match(
            new MatchId(this.id),
            this.board,
//            new ArrayList<>(this.moveHistory.stream()
//                    .map(JpaMoveRecordEntity::toDomain)
//                    .toList()),
                    this.moveHistory,
            new ArrayList<>(this.repetitionHistory),
            whitePlayer,
            blackPlayer,
            this.status,
            this.result == null ? null : this.result.toDomain(),
            this.startedAt,
            this.lastMoveAt,
            this.endedAt
        );
    }

}
