package be.kdg.ipj3.chess.backend.domain.match.board;

import org.jmolecules.ddd.annotation.ValueObject;

import java.util.Arrays;
import java.util.Optional;

@ValueObject
public final class Board {

    // Represents the 64 squares on a chess board
    // 0 = a1, 7 = b1, ..., 63 = h8
    private final Piece[] squares;

    // Game state metadata
    private final Color toMove;
    private final CastlingRights castlingRights;
    private final Square enPassantTarget; // null if none
    private final int halfMoveClock;
    private final int fullMoveNumber;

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

    // Does NOT validate. Validation is the job of domain services
    public Board apply(Move move) {
        Piece[] newSquares = Arrays.copyOf(this.squares, 64);

        // Identify the piece moving
        Piece movingPiece = getPieceAt(move.from())
                .orElseThrow(() -> new IllegalStateException("No piece at start square"));

        newSquares[move.from().index()] = null;
        newSquares[move.to().index()] = movingPiece;

        // Handle special rules like promotion, castling, en passant here as needed

        // Update game state metadata
        Color nextColor = this.toMove.opposite();
        int nextFullMove = (this.toMove == Color.BLACK) ? this.fullMoveNumber + 1 : this.fullMoveNumber;

        return new Board(
                newSquares,
                nextColor,
                updateCastlingRights(move, movingPiece),
                calculateEnPassantTarget(move, movingPiece),
                resetOrIncrementHalfMove(move, movingPiece),
                nextFullMove
        );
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

    /**
     * Important for persistence
     */
    public String toFen() {
        return FENGenerator.generate(this);
    }

    // Helpers

    private CastlingRights updateCastlingRights(Move move, Piece piece) {
        // Logic to remove rights if King or Rook moves
        return this.castlingRights;
    }

    private Square calculateEnPassantTarget(Move move, Piece piece) {
        // Logic to set target if Pawn moves 2 squares
        return null;
    }

    private int resetOrIncrementHalfMove(Move move, Piece piece) {
        // Reset if pawn move or capture, otherwise increment
        return 0;
    }

}
