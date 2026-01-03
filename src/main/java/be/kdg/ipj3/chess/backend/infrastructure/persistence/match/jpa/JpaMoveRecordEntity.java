//package be.kdg.ipj3.chess.backend.infrastructure.persistence.match.jpa;
//
//import be.kdg.ipj3.chess.backend.domain.match.MoveRecord;
//import be.kdg.ipj3.chess.backend.domain.match.board.Color;
//import be.kdg.ipj3.chess.backend.domain.match.board.Move;
//import be.kdg.ipj3.chess.backend.domain.match.board.Piece;
//import be.kdg.ipj3.chess.backend.domain.match.board.Square;
//import jakarta.persistence.*;
//
//import java.util.UUID;
//
//@Entity
//@Table(name = "match_moves")
//public class JpaMoveRecordEntity {
//
//    @Id
//    @GeneratedValue(strategy = GenerationType.UUID)
//    private UUID id;
//
//    @Enumerated(EnumType.STRING)
//    @Column(nullable = false)
//    private Square fromSquare;
//
//    @Enumerated(EnumType.STRING)
//    @Column(nullable = false)
//    private Square toSquare;
//
//    @Enumerated(EnumType.STRING)
//    private Piece.PieceType promotionType;
//
//    @Enumerated(EnumType.STRING)
//    @Column(nullable = false)
//    private Color colorMoved;
//
//    @Column(nullable = false)
//    private int moveNumber;
//
//    @Column(nullable = false)
//    private String fenSnapshot;
//
//    @ManyToOne(fetch = FetchType.LAZY)
//    @JoinColumn(name = "match_id", nullable = false)
//    private JpaMatchEntity match;
//
//    protected JpaMoveRecordEntity() { } // For JPA
//
//    public JpaMoveRecordEntity(
//            final Square fromSquare,
//            final Square toSquare,
//            final Piece.PieceType promotionType,
//            final Color colorMoved,
//            final int moveNumber,
//            final String fenSnapshot
//    ) {
//        this.fromSquare = fromSquare;
//        this.toSquare = toSquare;
//        this.promotionType = promotionType;
//        this.colorMoved = colorMoved;
//        this.moveNumber = moveNumber;
//        this.fenSnapshot = fenSnapshot;
//    }
//
//    // Setters
//
//    public void setMatch(JpaMatchEntity match) {
//        this.match = match;
//    }
//
//    // Mapping methods
//
//    public static JpaMoveRecordEntity fromDomain(final MoveRecord moveRecord) {
//        return new JpaMoveRecordEntity(
//                moveRecord.move().from(),
//                moveRecord.move().to(),
//                moveRecord.move().promotionType(),
//                moveRecord.colorMoved(),
//                moveRecord.moveNumber(),
//                moveRecord.fenSnapshot()
//        );
//    }
//
//    public MoveRecord toDomain() {
//        return new MoveRecord(
//                new Move(
//                        this.fromSquare,
//                        this.toSquare,
//                        this.promotionType
//                ),
//                this.colorMoved,
//                this.moveNumber,
//                this.fenSnapshot
//        );
//    }
//
//}
