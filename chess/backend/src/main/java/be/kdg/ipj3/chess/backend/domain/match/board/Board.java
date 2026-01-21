package be.kdg.ipj3.chess.backend.domain.match.board;

import org.jmolecules.ddd.annotation.ValueObject;

import java.util.Arrays;
import java.util.Optional;

@ValueObject
public final class Board {

    // Represents the 64 squares on a chess board
    // 0 = a1, 8 = b1, ..., 63 = h8
    private final Piece[] squares;

    // Game state metadata
    private final Color toMove;
    private final CastlingRights castlingRights;
    private final Square enPassantTarget; // null if none
    private final int halfMoveClock;
    private final int fullMoveNumber;
    private LastMove lastAppliedMove;

    public Board() {
        this.squares = new Piece[64];
        this.toMove = Color.WHITE;
        this.castlingRights = CastlingRights.all();
        this.enPassantTarget = null;
        this.halfMoveClock = 0;
        this.fullMoveNumber = 1;
    }

    Board(
            final Piece[] swaures,
            final Color toMove,
            final CastlingRights castlingRights,
            final Square enPassantTarget,
            final int halfMoveClock,
            final int fullMoveNumber
    ) {
        this.squares = swaures;
        this.toMove = toMove;
        this.castlingRights = castlingRights;
        this.enPassantTarget = enPassantTarget;
        this.halfMoveClock = halfMoveClock;
        this.fullMoveNumber = fullMoveNumber;
    }

    public static Board initialPosition() {
        return FENParser.parse("rnbqkbnr/pppppppp/8/8/8/8/PPPPPPPP/RNBQKBNR w KQkq - 0 1");
    }

    // Updaters

    // Does NOT validate. Validation is the job of domain services!!!
    public Board apply(Move move) {
        Piece[] newSquares = Arrays.copyOf(this.squares, 64);
        var lastMoveBuilder = new LastMove.LastMoveBuilder()
                .previousFen(this.toFen())
                .from(move.from())
                .to(move.to())
                .promotionPiece(move.promotionType());

        // Identify the piece moving and the piece being captured (if any)
        Piece movingPiece = getPieceAt(move.from())
                .orElseThrow(() -> new IllegalStateException("No piece at start square"));
        lastMoveBuilder
                .colorMoved(movingPiece.color())
                .pieceMoved(movingPiece.type());

        newSquares[move.from().index()] = null;

        Optional<Piece> capturedPieceOpt = getPieceAt(move.to());
        capturedPieceOpt.ifPresent(capturedPiece -> {
            lastMoveBuilder
                    .capturedPiece(capturedPiece.type());
        });

        // Handle Special moves (castling, en passant, promotion)
        if (isCastling(move, movingPiece)) {
            applyCastling(newSquares, move);
            lastMoveBuilder.isCastling(true);
        } else if (isEnPassantCapture(move, movingPiece)) {
            applyEnPassant(newSquares, move, movingPiece);
            lastMoveBuilder.isEnPassant(true);
        }

        if (move.isPromotion()) {
            newSquares[move.to().index()] = new Piece(movingPiece.color(), move.promotionType());
        } else {
            newSquares[move.to().index()] = movingPiece;
        }

        // Update game state metadata
        Color nextColor = this.toMove.opposite();
        int nextFullMove = (this.toMove == Color.BLACK) ? this.fullMoveNumber + 1 : this.fullMoveNumber;

        var updatedBoard = new Board(
                newSquares,
                nextColor,
                updateCastlingRights(move, movingPiece),
                calculateEnPassantTarget(move, movingPiece),
                updateHalfMoveClock(move, movingPiece),
                nextFullMove
        );

        updatedBoard.lastAppliedMove = lastMoveBuilder.build();

        return updatedBoard;
    }

    // Getters

    public Optional<Piece> getPieceAt(Square square) {
        return Optional.ofNullable(squares[square.index()]);
    }

    public boolean hasPiece(Square square, Color color) {
        return getPieceAt(square)
                .map(piece -> piece.color() == color)
                .orElse(false);
    }

    public Color getToMove() {
        return toMove;
    }

    public Piece[] getSquares() {
        return Arrays.copyOf(squares, squares.length);
    }

    public CastlingRights getCastlingRights() {
        return castlingRights;
    }

    public Square getEnPassantTarget() {
        return enPassantTarget;
    }

    public int getHalfMoveClock() {
        return halfMoveClock;
    }

    public int getFullMoveNumber() {
        return fullMoveNumber;
    }

    public String toFen() {
        return FENGenerator.generate(this);
    }

    public LastMove getLastAppliedMove() {
        return lastAppliedMove;
    }

    // --- State Updaters ---

    private void applyCastling(Piece[] newSquares, Move move) {
        boolean isKingSide = move.to().index() > move.from().index();
        int rankOffset = move.from().index() % 8; // 0 (White) or 7 (Black)

        int rookFromIndex = isKingSide ? rankOffset + 7 * 8 : rankOffset; // h1/h8 or a1/a8
        int rookToIndex = isKingSide ? rankOffset + 5 * 8 : rankOffset + 3 * 8; // f1/f8 or d1/d8

        // Move Rook
        Piece rook = newSquares[rookFromIndex];
        if (rook == null) throw new IllegalStateException("Rook missing for castling.");

        newSquares[rookFromIndex] = null;
        newSquares[rookToIndex] = rook;
    }

    private void applyEnPassant(Piece[] newSquares, Move move, Piece pawn) {
        // The victim is directly "behind" the destination (or rather, on the same rank as start)
        // White captures UP to rank 6, victim is DOWN on rank 5
        // Black captures DOWN to rank 3, victim is UP on rank 4
        int captureDirection = pawn.isWhite() ? -1 : 1;
        int victimIndex = move.to().index() + captureDirection;

        newSquares[victimIndex] = null;
    }

    private CastlingRights updateCastlingRights(Move move, Piece piece) {
        CastlingRights rights = this.castlingRights;

        // 1. If King moves, lose ALL rights for that color
        if (piece.type() == Piece.PieceType.KING) {
            return piece.isWhite() ? rights.removeWhite() : rights.removeBlack();
        }

        // 2. If Rook moves, lose specific side right
        if (piece.type() == Piece.PieceType.ROOK) {
            if (move.from().index() == 0) rights = rights.removeWhiteQueenSide();        // a1
            else if (move.from().index() == 7) rights = rights.removeBlackQueenSide();   // a8
            else if (move.from().index() == 56) rights = rights.removeWhiteKingSide();   // h1
            else if (move.from().index() == 63) rights = rights.removeBlackKingSide();   // h8
        }

        // 3. If Rook is CAPTURED, the opponent loses that side right
        // We check the destination square on the *original* board
        Piece capturedPiece = squares[move.to().index()];
        if (capturedPiece != null && capturedPiece.type() == Piece.PieceType.ROOK) {
            if (move.to().index() == 0) rights = rights.removeWhiteQueenSide();       // a1 captured
            else if (move.to().index() == 7) rights = rights.removeBlackQueenSide();  // a8 captured
            else if (move.to().index() == 56) rights = rights.removeWhiteKingSide();  // h1 captured
            else if (move.to().index() == 63) rights = rights.removeBlackKingSide();  // h8 captured
        }

        return rights;
    }

    private Square calculateEnPassantTarget(Move move, Piece piece) {
        if (piece.type() == Piece.PieceType.PAWN) {
            int diff = move.to().index() - move.from().index();
            // If moved 2 squares (16 indices)
            if (Math.abs(diff) == 2) {
                // Target is the square skipped over
                return Square.fromIndex((move.from().index() + move.to().index()) / 2);
            }
        }
        return null; // Reset target on any other move
    }

    private int updateHalfMoveClock(Move move, Piece piece) {
        // Reset to 0 if Pawn moved OR Capture occurred
        if (piece.type() == Piece.PieceType.PAWN || squares[move.to().index()] != null) {
            return 0;
        }
        return this.halfMoveClock + 1;
    }

    // --- Special Move Detectors ---

    private boolean isCastling(Move move, Piece piece) {
        if (piece.type() != Piece.PieceType.KING) return false;
        // King moves 2 squares horizontally
        return Math.abs(move.from().index() / 8 - move.to().index() / 8) == 2;
    }

    private boolean isEnPassantCapture(Move move, Piece piece) {
        if (piece.type() != Piece.PieceType.PAWN) return false;

        // If we move horizontally...
        if (Math.abs(move.from().index() / 8 - move.to().index() / 8) != 0) {
            // ...but the destination square is empty...
            // ...then it MUST be En Passant (since validation passed)
            return squares[move.to().index()] == null;
        }
        return false;
    }

}
