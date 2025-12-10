package be.kdg.ipj3.chess.backend.domain.match.board;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class BoardTest {

    @Test
    @DisplayName("Simple pawn move from initial position")
    void testSimplePawnMove() {
        Board board = Board.initialPosition();
        Move move = new Move(Square.fromString("e2"), Square.fromString("e4"));

        Board result = board.apply(move);

        assertEquals("rnbqkbnr/pppppppp/8/8/4P3/8/PPPP1PPP/RNBQKBNR b KQkq e3 0 1", result.toFen());
        assertEquals(Color.BLACK, result.getToMove());
        assertEquals(Square.fromString("e3"), result.getEnPassantTarget());
    }

    @Test
    @DisplayName("Knight move does not set en passant target")
    void testKnightMove() {
        Board board = Board.initialPosition();
        Move move = new Move(Square.fromString("g1"), Square.fromString("f3"));

        Board result = board.apply(move);

        assertEquals("rnbqkbnr/pppppppp/8/8/8/5N2/PPPPPPPP/RNBQKB1R b KQkq - 1 1", result.toFen());
        assertNull(result.getEnPassantTarget());
    }

    @Test
    @DisplayName("Pawn capture resets half-move clock")
    void testPawnCapture() {
        Board board = FENParser.parse("rnbqkbnr/ppp1pppp/8/3p4/4P3/8/PPPP1PPP/RNBQKBNR w KQkq d6 0 2");
        Move move = new Move(Square.fromString("e4"), Square.fromString("d5"));

        Board result = board.apply(move);

        assertEquals("rnbqkbnr/ppp1pppp/8/3P4/8/8/PPPP1PPP/RNBQKBNR b KQkq - 0 2", result.toFen());
        assertEquals(0, result.getHalfMoveClock());
    }

    @Test
    @DisplayName("White kingside castling")
    void testWhiteKingsideCastling() {
        Board board = FENParser.parse("rnbqkbnr/pppppppp/8/8/8/8/PPPPPPPP/RNBQK2R w KQkq - 0 1");
        Move move = new Move(Square.fromString("e1"), Square.fromString("g1"));

        Board result = board.apply(move);

        assertEquals("rnbqkbnr/pppppppp/8/8/8/8/PPPPPPPP/RNBQ1RK1 b kq - 1 1", result.toFen());
        assertFalse(result.getCastlingRights().canWhiteCastleKingSide());
        assertFalse(result.getCastlingRights().canWhiteCastleQueenSide());
    }

    @Test
    @DisplayName("White queenside castling")
    void testWhiteQueensideCastling() {
        Board board = FENParser.parse("rnbqkbnr/pppppppp/8/8/8/8/PPPPPPPP/R3KBNR w KQkq - 0 1");
        Move move = new Move(Square.fromString("e1"), Square.fromString("c1"));

        Board result = board.apply(move);

        assertEquals("rnbqkbnr/pppppppp/8/8/8/8/PPPPPPPP/2KR1BNR b kq - 1 1", result.toFen());
        assertFalse(result.getCastlingRights().canWhiteCastleKingSide());
        assertFalse(result.getCastlingRights().canWhiteCastleQueenSide());
    }

    @Test
    @DisplayName("Black kingside castling")
    void testBlackKingsideCastling() {
        Board board = FENParser.parse("rnbqk2r/pppppppp/8/8/8/8/PPPPPPPP/RNBQKBNR b KQkq - 0 1");
        Move move = new Move(Square.fromString("e8"), Square.fromString("g8"));

        Board result = board.apply(move);

        assertEquals("rnbq1rk1/pppppppp/8/8/8/8/PPPPPPPP/RNBQKBNR w KQ - 1 2", result.toFen());
        assertFalse(result.getCastlingRights().canBlackCastleKingSide());
        assertFalse(result.getCastlingRights().canBlackCastleQueenSide());
    }

    @Test
    @DisplayName("Black queenside castling")
    void testBlackQueensideCastling() {
        Board board = FENParser.parse("r3kbnr/pppppppp/8/8/8/8/PPPPPPPP/RNBQKBNR b KQkq - 0 1");
        Move move = new Move(Square.fromString("e8"), Square.fromString("c8"));

        Board result = board.apply(move);

        assertEquals("2kr1bnr/pppppppp/8/8/8/8/PPPPPPPP/RNBQKBNR w KQ - 1 2", result.toFen());
        assertFalse(result.getCastlingRights().canBlackCastleKingSide());
        assertFalse(result.getCastlingRights().canBlackCastleQueenSide());
    }

    @Test
    @DisplayName("En passant capture by white")
    void testEnPassantCaptureWhite() {
        Board board = FENParser.parse("rnbqkbnr/ppp1p1pp/8/3pPp2/8/8/PPPP1PPP/RNBQKBNR w KQkq d6 0 3");
        Move move = new Move(Square.fromString("e5"), Square.fromString("d6"));

        Board result = board.apply(move);

        assertEquals("rnbqkbnr/ppp1p1pp/3P4/5p2/8/8/PPPP1PPP/RNBQKBNR b KQkq - 0 3", result.toFen());
        assertNull(result.getEnPassantTarget());
    }

    @Test
    @DisplayName("En passant capture by black")
    void testEnPassantCaptureBlack() {
        Board board = FENParser.parse("rnbqkbnr/pppp1ppp/8/8/3Pp3/8/PPP1PPPP/RNBQKBNR b KQkq d3 0 2");
        Move move = new Move(Square.fromString("e4"), Square.fromString("d3"));

        Board result = board.apply(move);

        assertEquals("rnbqkbnr/pppp1ppp/8/8/8/3p4/PPP1PPPP/RNBQKBNR w KQkq - 0 3", result.toFen());
        assertNull(result.getEnPassantTarget());
    }

    @Test
    @DisplayName("Pawn promotion to queen")
    void testPawnPromotionQueen() {
        Board board = FENParser.parse("rnbqkbnr/ppppppPp/8/8/8/8/PPPPPPP1/RNBQKBNR w KQkq - 0 1");
        Move move = new Move(Square.fromString("g7"), Square.fromString("g8"), Piece.PieceType.QUEEN);

        Board result = board.apply(move);

        assertEquals("rnbqkbQr/pppppp1p/8/8/8/8/PPPPPPP1/RNBQKBNR b KQkq - 0 1", result.toFen());
    }

    @Test
    @DisplayName("Pawn promotion to knight")
    void testPawnPromotionKnight() {
        Board board = FENParser.parse("rnbqkbnr/ppppppPp/8/8/8/8/PPPPPPP1/RNBQKBNR w KQkq - 0 1");
        Move move = new Move(Square.fromString("g7"), Square.fromString("g8"), Piece.PieceType.KNIGHT);

        Board result = board.apply(move);

        assertEquals("rnbqkbNr/pppppp1p/8/8/8/8/PPPPPPP1/RNBQKBNR b KQkq - 0 1", result.toFen());
    }

    @Test
    @DisplayName("Rook move loses castling rights on that side")
    void testRookMoveLosesCastlingRights() {
        Board board = Board.initialPosition();
        Move move = new Move(Square.fromString("a1"), Square.fromString("a2"));

        Board result = board.apply(move);

        assertEquals("rnbqkbnr/pppppppp/8/8/8/8/RPPPPPPP/1NBQKBNR b Kkq - 0 1", result.toFen());
        assertFalse(result.getCastlingRights().canWhiteCastleQueenSide());
        assertTrue(result.getCastlingRights().canWhiteCastleKingSide());
    }

    @Test
    @DisplayName("Capturing opponent's rook loses their castling rights")
    void testCapturingRookLosesCastlingRights() {
        Board board = FENParser.parse("rnbqkbnr/pppppppp/8/8/8/8/PPPPPPPP/RNBQKB1R w KQkq - 0 1");
        Move move = new Move(Square.fromString("h1"), Square.fromString("h8"));

        Board result = board.apply(move);

        assertEquals("rnbqkbnR/pppppppp/8/8/8/8/PPPPPPPP/RNBQKB2 b Qq - 0 1", result.toFen());
        assertFalse(result.getCastlingRights().canBlackCastleKingSide());
        assertTrue(result.getCastlingRights().canBlackCastleQueenSide());
    }

    @Test
    @DisplayName("Full move number increments after black's turn")
    void testFullMoveNumberIncrement() {
        Board board = FENParser.parse("rnbqkbnr/pppppppp/8/8/4P3/8/PPPP1PPP/RNBQKBNR b KQkq e3 0 1");
        Move move = new Move(Square.fromString("e7"), Square.fromString("e5"));

        Board result = board.apply(move);

        assertEquals("rnbqkbnr/pppp1ppp/8/4p3/4P3/8/PPPP1PPP/RNBQKBNR w KQkq e6 0 2", result.toFen());
        assertEquals(2, result.getFullMoveNumber());
    }

    @Test
    @DisplayName("Half-move clock increments on non-pawn, non-capture move")
    void testHalfMoveClockIncrement() {
        Board board = FENParser.parse("rnbqkbnr/pppppppp/8/8/8/8/PPPPPPPP/RNBQKBNR w KQkq - 0 1");
        Move move = new Move(Square.fromString("g1"), Square.fromString("f3"));

        Board result = board.apply(move);

        assertEquals("rnbqkbnr/pppppppp/8/8/8/5N2/PPPPPPPP/RNBQKB1R b KQkq - 1 1", result.toFen());
        assertEquals(1, result.getHalfMoveClock());
    }

    @Test
    @DisplayName("Half-move clock resets on capture")
    void testHalfMoveClockResetOnCapture() {
        Board board = FENParser.parse("rnbqkbnr/ppp1pppp/8/3p4/4P3/8/PPPP1PPP/RNBQKBNR w KQkq - 0 2");
        Move move = new Move(Square.fromString("e4"), Square.fromString("d5"));

        Board result = board.apply(move);

        assertEquals(0, result.getHalfMoveClock());
    }

    @Test
    @DisplayName("Multiple consecutive pawn moves with en passant opportunities")
    void testConsecutivePawnMovesWithEnPassant() {
        Board board = Board.initialPosition();

        // 1. e4
        board = board.apply(new Move(Square.fromString("e2"), Square.fromString("e4")));
        assertEquals("rnbqkbnr/pppppppp/8/8/4P3/8/PPPP1PPP/RNBQKBNR b KQkq e3 0 1", board.toFen());

        // 2. ...c5
        board = board.apply(new Move(Square.fromString("c7"), Square.fromString("c5")));
        assertEquals("rnbqkbnr/pp1ppppp/8/2p5/4P3/8/PPPP1PPP/RNBQKBNR w KQkq c6 0 2", board.toFen());

        // 3. Nf3 (en passant target should clear)
        board = board.apply(new Move(Square.fromString("g1"), Square.fromString("f3")));
        assertNull(board.getEnPassantTarget());

        // 4. ...d5 (new en passant)
        board = board.apply(new Move(Square.fromString("d7"), Square.fromString("d5")));
        assertEquals(Square.fromString("d6"), board.getEnPassantTarget());

        // 5. exd5 (en passant capture)
        board = board.apply(new Move(Square.fromString("e4"), Square.fromString("d5")));
        assertEquals("rnbqkbnr/pp2pppp/8/2pP4/8/5N2/PPPP1PPP/RNBQKB1R b KQkq - 0 3", board.toFen());
    }

    @Test
    @DisplayName("Castling with rook capture - both sides lose rights")
    void testCastlingRightsComplexScenario() {
        // Setup: White can castle both sides, black has lost kingside
        Board board = FENParser.parse("r3k2r/pppppppp/8/8/8/8/PPPPPPPP/R3K2R w KQq - 0 1");

        // White captures black's h8 rook
        board = board.apply(new Move(Square.fromString("h1"), Square.fromString("h8")));

        // Black should lose kingside castling rights now
        // Validator blocks other castling move
        assertFalse(board.getCastlingRights().canBlackCastleKingSide());

        // White should lose kingside only
        assertFalse(board.getCastlingRights().canWhiteCastleKingSide());
        assertTrue(board.getCastlingRights().canWhiteCastleQueenSide());

        assertEquals("r3k2R/pppppppp/8/8/8/8/PPPPPPPP/R3K3 b Qq - 0 1", board.toFen());
    }

    @Test
    @DisplayName("Promotion with capture resets half-move clock")
    void testPromotionWithCapture() {
        Board board = FENParser.parse("rnbqkb1r/ppppppPp/8/8/8/8/PPPPPPP1/RNBQKBNR w KQkq - 5 4");

        // Promote and capture knight on g8
        Move move = new Move(Square.fromString("g7"), Square.fromString("g8"), Piece.PieceType.QUEEN);
        Board result = board.apply(move);

        assertEquals("rnbqkbQr/pppppp1p/8/8/8/8/PPPPPPP1/RNBQKBNR b KQkq - 0 4", result.toFen());
        assertEquals(0, result.getHalfMoveClock()); // Reset due to capture
    }

    @Test
    @DisplayName("Both players castle in sequence")
    void testBothPlayersCastle() {
        Board board = FENParser.parse("r3k2r/pppppppp/8/8/8/8/PPPPPPPP/R3K2R w KQkq - 0 1");

        // White castles kingside
        board = board.apply(new Move(Square.fromString("e1"), Square.fromString("g1")));
        assertEquals("r3k2r/pppppppp/8/8/8/8/PPPPPPPP/R4RK1 b kq - 1 1", board.toFen());

        // Black castles queenside
        board = board.apply(new Move(Square.fromString("e8"), Square.fromString("c8")));
        assertEquals("2kr3r/pppppppp/8/8/8/8/PPPPPPPP/R4RK1 w - - 2 2", board.toFen());

        // All castling rights should be gone
        assertFalse(board.getCastlingRights().canWhiteCastleKingSide());
        assertFalse(board.getCastlingRights().canWhiteCastleQueenSide());
        assertFalse(board.getCastlingRights().canBlackCastleKingSide());
        assertFalse(board.getCastlingRights().canBlackCastleQueenSide());
    }

    @Test
    @DisplayName("En passant followed by immediate counter en passant")
    void testBackToBackEnPassant() {
        Board board = FENParser.parse("rnbqkbnr/ppp1pppp/8/8/3pP3/8/PPPP1PPP/RNBQKBNR b KQkq e3 0 2");

        // Black captures en passant
        board = board.apply(new Move(Square.fromString("d4"), Square.fromString("e3")));
        assertEquals("rnbqkbnr/ppp1pppp/8/8/8/4p3/PPPP1PPP/RNBQKBNR w KQkq - 0 3", board.toFen());

        // White responds with d2-d4 creating new en passant opportunity
        board = board.apply(new Move(Square.fromString("d2"), Square.fromString("d4")));
        assertEquals("rnbqkbnr/ppp1pppp/8/8/3P4/4p3/PPP2PPP/RNBQKBNR b KQkq d3 0 3", board.toFen());
        assertEquals(Square.fromString("d3"), board.getEnPassantTarget());
    }

    @Test
    @DisplayName("Pawn chain advances with multiple captures")
    void testPawnChainWithCaptures() {
        Board board = FENParser.parse("rnbqkbnr/pppppppp/8/8/8/8/PPPPPPPP/RNBQKBNR w KQkq - 0 1");

        // 1. e4
        board = board.apply(new Move(Square.fromString("e2"), Square.fromString("e4")));
        // 2. ...d5
        board = board.apply(new Move(Square.fromString("d7"), Square.fromString("d5")));
        // 3. exd5
        board = board.apply(new Move(Square.fromString("e4"), Square.fromString("d5")));
        assertEquals(0, board.getHalfMoveClock()); // Reset on capture

        // 4. ...e6
        board = board.apply(new Move(Square.fromString("e7"), Square.fromString("e6")));
        // 5. dxe6
        board = board.apply(new Move(Square.fromString("d5"), Square.fromString("e6")));
        assertEquals("rnbqkbnr/ppp2ppp/4P3/8/8/8/PPPP1PPP/RNBQKBNR b KQkq - 0 3", board.toFen());
        assertEquals(0, board.getHalfMoveClock());
    }

    @Test
    @DisplayName("All four promotions in one game")
    void testMultiplePromotions() {
        // White pawn ready to promote on each file
        Board board = FENParser.parse("4k3/P1P1P1P1/8/8/8/8/8/4K3 w - - 0 1");

        // Promote to Queen
        board = board.apply(new Move(Square.fromString("a7"), Square.fromString("a8"), Piece.PieceType.QUEEN));
        assertTrue(board.getPieceAt(Square.fromString("a8")).map(p -> p.type() == Piece.PieceType.QUEEN).orElse(false));

        board = board.apply(new Move(Square.fromString("e8"), Square.fromString("d8"))); // Black king moves

        // Promote to Rook
        board = board.apply(new Move(Square.fromString("c7"), Square.fromString("c8"), Piece.PieceType.ROOK));
        assertTrue(board.getPieceAt(Square.fromString("c8")).map(p -> p.type() == Piece.PieceType.ROOK).orElse(false));

        board = board.apply(new Move(Square.fromString("d8"), Square.fromString("e8"))); // Black king moves

        // Promote to Bishop
        board = board.apply(new Move(Square.fromString("e7"), Square.fromString("e8"), Piece.PieceType.BISHOP));
        assertTrue(board.getPieceAt(Square.fromString("e8")).map(p -> p.type() == Piece.PieceType.BISHOP).orElse(false));
    }

    @Test
    @DisplayName("Half-move clock reaches 50 (draw scenario)")
    void testFiftyMoveRule() {
        Board board = FENParser.parse("4k3/8/8/8/8/8/8/4K3 w - - 49 100");

        // One more non-pawn, non-capture move
        board = board.apply(new Move(Square.fromString("e1"), Square.fromString("e2")));

        assertEquals(50, board.getHalfMoveClock());
        assertEquals("4k3/8/8/8/8/8/4K3/8 b - - 50 100", board.toFen());
    }

    @Test
    @DisplayName("Rook moves from corner then returns - castling rights stay lost")
    void testRookMovementPermanentlyLosesCastlingRights() {
        Board board = Board.initialPosition();

        // Move rook away from a1
        board = board.apply(new Move(Square.fromString("a1"), Square.fromString("a3")));
        assertFalse(board.getCastlingRights().canWhiteCastleQueenSide());

        board = board.apply(new Move(Square.fromString("a7"), Square.fromString("a6"))); // Black moves

        // Move rook back to a1
        board = board.apply(new Move(Square.fromString("a3"), Square.fromString("a1")));

        // Rights should STILL be lost
        assertFalse(board.getCastlingRights().canWhiteCastleQueenSide());
        assertEquals("rnbqkbnr/1ppppppp/p7/8/8/8/PPPPPPPP/RNBQKBNR b Kkq - 1 2", board.toFen());
    }

    @Test
    @DisplayName("Complex game sequence with all special moves")
    void testCompleteGameScenario() {
        Board board = Board.initialPosition();

        // Scholar's Mate-like sequence with special moves
        board = board.apply(new Move(Square.fromString("e2"), Square.fromString("e4"))); // En passant target set
        assertEquals(Square.fromString("e3"), board.getEnPassantTarget());

        board = board.apply(new Move(Square.fromString("e7"), Square.fromString("e5")));
        assertEquals(Square.fromString("e6"), board.getEnPassantTarget()); // Updated en passant target

        board = board.apply(new Move(Square.fromString("g1"), Square.fromString("f3"))); // Knight out

        assertNull(board.getEnPassantTarget()); // En passant target cleared

        board = board.apply(new Move(Square.fromString("b8"), Square.fromString("c6")));
        board = board.apply(new Move(Square.fromString("f1"), Square.fromString("c4"))); // Bishop out
        board = board.apply(new Move(Square.fromString("g8"), Square.fromString("f6")));

        // White castles
        board = board.apply(new Move(Square.fromString("e1"), Square.fromString("g1")));
        assertEquals("r1bqkb1r/pppp1ppp/2n2n2/4p3/2B1P3/5N2/PPPP1PPP/RNBQ1RK1 b kq - 5 4", board.toFen());

        // Black castles
        board = board.apply(new Move(Square.fromString("d7"), Square.fromString("d6")));
        board = board.apply(new Move(Square.fromString("d2"), Square.fromString("d3")));
        board = board.apply(new Move(Square.fromString("c8"), Square.fromString("e6")));
        board = board.apply(new Move(Square.fromString("b1"), Square.fromString("c3")));

        // Verify game state integrity
        assertFalse(board.getCastlingRights().canWhiteCastleKingSide());
        assertFalse(board.getCastlingRights().canWhiteCastleQueenSide());
        assertTrue(board.getCastlingRights().canBlackCastleKingSide());
        assertTrue(board.getCastlingRights().canBlackCastleQueenSide());
        assertEquals(Color.BLACK, board.getToMove());
    }

    @Test
    @DisplayName("Underpromotion to avoid stalemate")
    void testUnderpromotionStrategic() {
        // Position where promoting to queen would be stalemate
        Board board = FENParser.parse("7k/5KP1/8/8/8/8/8/8 w - - 0 1");

        // Underpromote to knight (or rook) instead of queen
        Board result = board.apply(new Move(Square.fromString("g7"), Square.fromString("g8"), Piece.PieceType.KNIGHT));

        assertEquals("6Nk/5K2/8/8/8/8/8/8 b - - 0 1", result.toFen());
        assertTrue(result.getPieceAt(Square.fromString("g8")).map(p -> p.type() == Piece.PieceType.KNIGHT).orElse(false));
    }

    @Test
    @DisplayName("En passant capture on both sides of the board")
    void testEnPassantOnEdges() {
        // Setup: Black pawn on a5, white pawn moves b2-b4
        Board board = FENParser.parse("rnbqkbnr/1ppppppp/8/8/p7/8/PPPPPPPP/RNBQKBNR w KQkq - 0 1");

        board = board.apply(new Move(Square.fromString("b2"), Square.fromString("b4")));
        assertEquals(Square.fromString("b3"), board.getEnPassantTarget());

        // Black captures en passant on b-file
        board = board.apply(new Move(Square.fromString("a4"), Square.fromString("b3")));
        assertEquals("rnbqkbnr/1ppppppp/8/8/8/1p6/P1PPPPPP/RNBQKBNR w KQkq - 0 2", board.toFen());

        // Now test h-file
        board = FENParser.parse("rnbqkbnr/ppppppp1/8/8/7p/8/PPPPPPPP/RNBQKBNR w KQkq - 0 1");
        board = board.apply(new Move(Square.fromString("g2"), Square.fromString("g4")));
        board = board.apply(new Move(Square.fromString("h4"), Square.fromString("g3")));
        assertEquals("rnbqkbnr/ppppppp1/8/8/8/6p1/PPPPPP1P/RNBQKBNR w KQkq - 0 2", board.toFen());
    }

}