package be.kdg.ipj3.chess.backend.domain.match.board;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import static org.junit.jupiter.api.Assertions.*;

class FENParserTest {

    @Test
    void parse_shouldParseStandardStartingPosition() {
        String fen = "rnbqkbnr/pppppppp/8/8/8/8/PPPPPPPP/RNBQKBNR w KQkq - 0 1";

        Board board = FENParser.parse(fen);

        assertNotNull(board);
        assertEquals(Color.WHITE, board.getToMove());
        assertEquals(0, board.getHalfMoveClock());
        assertEquals(1, board.getFullMoveNumber());
    }

    @Test
    void parse_shouldParseActiveColor() {
        String fenWhite = "8/8/8/8/8/8/8/8 w - - 0 1";
        String fenBlack = "8/8/8/8/8/8/8/8 b - - 0 1";

        assertEquals(Color.WHITE, FENParser.parse(fenWhite).getToMove());
        assertEquals(Color.BLACK, FENParser.parse(fenBlack).getToMove());
    }

    @Test
    void parse_shouldParseCastlingRights() {
        String fen = "8/8/8/8/8/8/8/8 w KQkq - 0 1";

        Board board = FENParser.parse(fen);
        CastlingRights rights = board.getCastlingRights();

        assertTrue(rights.canWhiteCastleKingSide());
        assertTrue(rights.canWhiteCastleQueenSide());
        assertTrue(rights.canBlackCastleKingSide());
        assertTrue(rights.canBlackCastleQueenSide());
    }

    @Test
    void parse_shouldParseNoCastlingRights() {
        String fen = "8/8/8/8/8/8/8/8 w - - 0 1";

        Board board = FENParser.parse(fen);
        CastlingRights rights = board.getCastlingRights();

        assertFalse(rights.canWhiteCastleKingSide());
        assertFalse(rights.canWhiteCastleQueenSide());
        assertFalse(rights.canBlackCastleKingSide());
        assertFalse(rights.canBlackCastleQueenSide());
    }

    @Test
    void parse_shouldParseEnPassantSquare() {
        String fen = "8/8/8/8/8/8/8/8 w - e3 0 1";

        Board board = FENParser.parse(fen);

        assertNotNull(board.getEnPassantTarget());
        assertEquals("E3", board.getEnPassantTarget().toString());
    }

    @Test
    void parse_shouldHandleNoEnPassantSquare() {
        String fen = "8/8/8/8/8/8/8/8 w - - 0 1";

        Board board = FENParser.parse(fen);

        assertNull(board.getEnPassantTarget());
    }

    @Test
    void parse_shouldParseHalfMoveClockAndFullMoveNumber() {
        String fen = "8/8/8/8/8/8/8/8 w - - 42 17";

        Board board = FENParser.parse(fen);

        assertEquals(42, board.getHalfMoveClock());
        assertEquals(17, board.getFullMoveNumber());
    }

    @ParameterizedTest
    @ValueSource(strings = {"", "   ", "rnbqkbnr/pppppppp/8/8/8/8/PPPPPPPP/RNBQKBNR w KQkq"})
    void parse_shouldThrowException_whenFENIsInvalid(String fen) {
        assertThrows(IllegalArgumentException.class, () -> FENParser.parse(fen));
    }

    @Test
    void parse_shouldThrowException_whenFENIsNull() {
        assertThrows(IllegalArgumentException.class, () -> FENParser.parse(null));
    }

    @Test
    void parse_shouldThrowException_whenFENHasWrongNumberOfRanks() {
        String fen = "rnbqkbnr/pppppppp/8/8/8/PPPPPPPP/RNBQKBNR w KQkq - 0 1";

        assertThrows(IllegalArgumentException.class, () -> FENParser.parse(fen));
    }

    @Test
    void parse_shouldThrowException_whenFENContainsUnknownPieceChar() {
        String fen = "rnbqkbnr/pppppppp/8/8/8/8/PPPPPPPP/RNBQKXNR w KQkq - 0 1";

        assertThrows(IllegalArgumentException.class, () -> FENParser.parse(fen));
    }

    @Test
    void parse_shouldParsePiecePlacementCorrectly() {
        String fen = "r6r/8/8/8/4P3/8/8/R6R w - - 0 1";

        Board board = FENParser.parse(fen);
        Piece[] squares = board.getSquares();

        assertEquals(Piece.PieceType.ROOK, squares[0].type());
        assertEquals(Color.WHITE, squares[0].color());
        assertEquals(Piece.PieceType.ROOK, squares[63].type());
        assertEquals(Color.BLACK, squares[63].color());
        assertEquals(Piece.PieceType.PAWN, squares[35].type());
        assertEquals(Color.WHITE, squares[35].color());
    }

}