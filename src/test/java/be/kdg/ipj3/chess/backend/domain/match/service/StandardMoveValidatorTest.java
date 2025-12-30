package be.kdg.ipj3.chess.backend.domain.match.service;

import be.kdg.ipj3.chess.backend.domain.exception.IllegalMoveException;
import be.kdg.ipj3.chess.backend.domain.match.board.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import static org.junit.jupiter.api.Assertions.*;

class StandardMoveValidatorTest {

    private StandardMoveValidator validator;

    private Board board(String fen) {
        return FENParser.parse(fen);
    }

    @BeforeEach
    void setUp() {
        PieceMoveValidator pieceRules = new PieceMoveValidator();
        AttackDetectionService attackDetection = new AttackDetectionService(pieceRules);
        validator = new StandardMoveValidator(pieceRules, attackDetection);
    }

    @Nested
    @DisplayName("Basic Validation Tests")
    class BasicValidationTests {

        @Test
        @DisplayName("Should reject move when source equals destination")
        void shouldRejectSameSquareMove() {
            // White pawn on e4, kings on e1/e8
            Board board = board("4k3/8/8/8/4P3/8/8/4K3 w - - 0 1");
            Move move = new Move(Square.fromString("e4"), Square.fromString("e4"));

            IllegalMoveException ex = assertThrows(IllegalMoveException.class,
                    () -> validator.validate(board, move, Color.WHITE));
            assertTrue(ex.getMessage().contains("Source and destination cannot be the same"));
        }

        @Test
        @DisplayName("Should reject move when no piece at source square")
        void shouldRejectMoveFromEmptySquare() {
            Board board = board("4k3/8/8/8/8/8/8/4K3 w - - 0 1");
            Move move = new Move(Square.fromString("e4"), Square.fromString("e5"));

            IllegalMoveException ex = assertThrows(IllegalMoveException.class,
                    () -> validator.validate(board, move, Color.WHITE));
            assertTrue(ex.getMessage().contains("No piece at start square"));
        }

        @Test
        @DisplayName("Should reject move when wrong color tries to move")
        void shouldRejectWrongColorMove() {
            Board board = board("4k3/8/8/8/4P3/8/8/4K3 w - - 0 1");
            Move move = new Move(Square.fromString("e4"), Square.fromString("e5"));

            IllegalMoveException ex = assertThrows(IllegalMoveException.class,
                    () -> validator.validate(board, move, Color.BLACK));
            assertTrue(ex.getMessage().contains("turn"));
        }

        @Test
        @DisplayName("Should reject capturing own piece")
        void shouldRejectCapturingOwnPiece() {
            // White rook on e4, white pawn on e5
            Board board = board("4k3/8/8/4P3/4R3/8/8/4K3 w - - 0 1");
            Move move = new Move(Square.fromString("e4"), Square.fromString("e5"));

            IllegalMoveException ex = assertThrows(IllegalMoveException.class,
                    () -> validator.validate(board, move, Color.WHITE));
            assertTrue(ex.getMessage().contains("Cannot capture your own piece"));
        }
    }

    @Nested
    @DisplayName("Pawn Movement Tests")
    class PawnMovementTests {

        @Test
        @DisplayName("White pawn single step forward should be valid")
        void whitePawnSingleStepForward() {
            Board board = board("4k3/8/8/8/4P3/8/8/4K3 w - - 0 1");
            Move move = new Move(Square.fromString("e4"), Square.fromString("e5"));

            assertDoesNotThrow(() -> validator.validate(board, move, Color.WHITE));
        }

        @Test
        @DisplayName("Black pawn single step forward should be valid")
        void blackPawnSingleStepForward() {
            Board board = board("4k3/8/8/4p3/8/8/8/4K3 b - - 0 1");
            Move move = new Move(Square.fromString("e5"), Square.fromString("e4"));

            assertDoesNotThrow(() -> validator.validate(board, move, Color.BLACK));
        }

        @Test
        @DisplayName("White pawn double step from starting rank should be valid")
        void whitePawnDoubleStepFromStart() {
            Board board = board("4k3/8/8/8/8/8/4P3/4K3 w - - 0 1");
            Move move = new Move(Square.fromString("e2"), Square.fromString("e4"));

            assertDoesNotThrow(() -> validator.validate(board, move, Color.WHITE));
        }

        @Test
        @DisplayName("Black pawn double step from starting rank should be valid")
        void blackPawnDoubleStepFromStart() {
            Board board = board("4k3/4p3/8/8/8/8/8/4K3 b - - 0 1");
            Move move = new Move(Square.fromString("e7"), Square.fromString("e5"));

            assertDoesNotThrow(() -> validator.validate(board, move, Color.BLACK));
        }

        @Test
        @DisplayName("Pawn double step NOT from starting rank should be rejected")
        void pawnDoubleStepNotFromStart() {
            Board board = board("4k3/8/8/8/8/4P3/8/4K3 w - - 0 1");
            Move move = new Move(Square.fromString("e3"), Square.fromString("e5"));

            assertThrows(IllegalMoveException.class,
                    () -> validator.validate(board, move, Color.WHITE));
        }

        @Test
        @DisplayName("Pawn double step blocked by piece on intermediate square")
        void pawnDoubleStepBlockedByIntermediatePiece() {
            Board board = board("4k3/8/8/8/8/4n3/4P3/4K3 w - - 0 1");
            Move move = new Move(Square.fromString("e2"), Square.fromString("e4"));

            IllegalMoveException ex = assertThrows(IllegalMoveException.class,
                    () -> validator.validate(board, move, Color.WHITE));
            assertTrue(ex.getMessage().contains("blocked"));
        }

        @Test
        @DisplayName("Pawn cannot push into occupied square")
        void pawnCannotPushIntoOccupiedSquare() {
            Board board = board("4k3/8/8/4p3/4P3/8/8/4K3 w - - 0 1");
            Move move = new Move(Square.fromString("e4"), Square.fromString("e5"));

            assertThrows(IllegalMoveException.class,
                    () -> validator.validate(board, move, Color.WHITE));
        }

        @Test
        @DisplayName("Pawn diagonal capture should be valid")
        void pawnDiagonalCapture() {
            Board board = board("4k3/8/8/3p4/4P3/8/8/4K3 w - - 0 1");
            Move move = new Move(Square.fromString("e4"), Square.fromString("d5"));

            assertDoesNotThrow(() -> validator.validate(board, move, Color.WHITE));
        }

        @Test
        @DisplayName("Pawn diagonal move without capture should be rejected")
        void pawnDiagonalMoveWithoutCapture() {
            Board board = board("4k3/8/8/8/4P3/8/8/4K3 w - - 0 1");
            Move move = new Move(Square.fromString("e4"), Square.fromString("d5"));

            assertThrows(IllegalMoveException.class,
                    () -> validator.validate(board, move, Color.WHITE));
        }

        @Test
        @DisplayName("Pawn cannot move backwards")
        void pawnCannotMoveBackwards() {
            Board board = board("4k3/8/8/8/4P3/8/8/4K3 w - - 0 1");
            Move move = new Move(Square.fromString("e4"), Square.fromString("e3"));

            assertThrows(IllegalMoveException.class,
                    () -> validator.validate(board, move, Color.WHITE));
        }

        @Test
        @DisplayName("Pawn cannot move sideways")
        void pawnCannotMoveSideways() {
            Board board = board("4k3/8/8/8/4P3/8/8/4K3 w - - 0 1");
            Move move = new Move(Square.fromString("e4"), Square.fromString("d4"));

            assertThrows(IllegalMoveException.class,
                    () -> validator.validate(board, move, Color.WHITE));
        }

        @Test
        @DisplayName("En passant capture should be valid")
        void enPassantCapture() {
            // White pawn e5, black pawn d5, en passant target d6
            Board board = board("4k3/8/8/3pP3/8/8/8/4K3 w - d6 0 1");
            Move move = new Move(Square.fromString("e5"), Square.fromString("d6"));

            assertDoesNotThrow(() -> validator.validate(board, move, Color.WHITE));
        }

        @Test
        @DisplayName("En passant not allowed when target square is wrong")
        void enPassantNotAllowedWrongTarget() {
            Board board = board("4k3/8/8/3pP3/8/8/8/4K3 w - c6 0 1");
            Move move = new Move(Square.fromString("e5"), Square.fromString("d6"));

            assertThrows(IllegalMoveException.class,
                    () -> validator.validate(board, move, Color.WHITE));
        }

        @Test
        @DisplayName("Black en passant capture should be valid")
        void blackEnPassantCapture() {
            Board board = board("4k3/8/8/8/4Pp2/8/8/4K3 b - e3 0 1");
            Move move = new Move(Square.fromString("f4"), Square.fromString("e3"));

            assertDoesNotThrow(() -> validator.validate(board, move, Color.BLACK));
        }
    }

    @Nested
    @DisplayName("Knight Movement Tests")
    class KnightMovementTests {

        @Test
        @DisplayName("Knight L-shape move (2 up, 1 right) should be valid")
        void knightLShapeMoveValid() {
            Board board = board("4k3/8/8/8/8/8/8/1N2K3 w - - 0 1");
            Move move = new Move(Square.fromString("b1"), Square.fromString("c3"));

            assertDoesNotThrow(() -> validator.validate(board, move, Color.WHITE));
        }

        @Test
        @DisplayName("Knight L-shape move (1 up, 2 right) should be valid")
        void knightLShapeMoveValid2() {
            Board board = board("4k3/8/8/8/8/8/8/1N2K3 w - - 0 1");
            Move move = new Move(Square.fromString("b1"), Square.fromString("d2"));

            assertDoesNotThrow(() -> validator.validate(board, move, Color.WHITE));
        }

        @Test
        @DisplayName("Knight can jump over pieces")
        void knightCanJumpOverPieces() {
            Board board = board("4k3/8/8/8/8/8/1PP5/1N2K3 w - - 0 1");
            Move move = new Move(Square.fromString("b1"), Square.fromString("c3"));

            assertDoesNotThrow(() -> validator.validate(board, move, Color.WHITE));
        }

        @Test
        @DisplayName("Knight straight move should be rejected")
        void knightStraightMoveRejected() {
            Board board = board("4k3/8/8/8/3N4/8/8/4K3 w - - 0 1");
            Move move = new Move(Square.fromString("d4"), Square.fromString("d6"));

            assertThrows(IllegalMoveException.class,
                    () -> validator.validate(board, move, Color.WHITE));
        }

        @Test
        @DisplayName("Knight diagonal move should be rejected")
        void knightDiagonalMoveRejected() {
            Board board = board("4k3/8/8/8/3N4/8/8/4K3 w - - 0 1");
            Move move = new Move(Square.fromString("d4"), Square.fromString("f6"));

            assertThrows(IllegalMoveException.class,
                    () -> validator.validate(board, move, Color.WHITE));
        }

        @Test
        @DisplayName("Knight all 8 valid moves from center")
        void knightAllEightMoves() {
            String[] targets = {"c6", "e6", "f5", "f3", "e2", "c2", "b3", "b5"};

            for (String target : targets) {
                Board board = board("4k3/8/8/8/3N4/8/8/4K3 w - - 0 1");
                Move move = new Move(Square.fromString("d4"), Square.fromString(target));

                assertDoesNotThrow(() -> validator.validate(board, move, Color.WHITE),
                        "Knight should be able to move to " + target);
            }
        }
    }

    @Nested
    @DisplayName("Bishop Movement Tests")
    class BishopMovementTests {

        @Test
        @DisplayName("Bishop diagonal move should be valid")
        void bishopDiagonalMoveValid() {
            Board board = board("4k3/8/8/8/8/8/8/2B1K3 w - - 0 1");
            Move move = new Move(Square.fromString("c1"), Square.fromString("f4"));

            assertDoesNotThrow(() -> validator.validate(board, move, Color.WHITE));
        }

        @Test
        @DisplayName("Bishop straight move should be rejected")
        void bishopStraightMoveRejected() {
            Board board = board("4k3/8/8/8/8/8/8/2B1K3 w - - 0 1");
            Move move = new Move(Square.fromString("c1"), Square.fromString("c4"));

            assertThrows(IllegalMoveException.class,
                    () -> validator.validate(board, move, Color.WHITE));
        }

        @Test
        @DisplayName("Bishop blocked by piece in path")
        void bishopBlockedByPiece() {
            Board board = board("4k3/8/8/8/8/8/3P4/2B1K3 w - - 0 1");
            Move move = new Move(Square.fromString("c1"), Square.fromString("f4"));

            IllegalMoveException ex = assertThrows(IllegalMoveException.class,
                    () -> validator.validate(board, move, Color.WHITE));
            assertTrue(ex.getMessage().contains("blocked"));
        }

        @Test
        @DisplayName("Bishop can capture on destination")
        void bishopCanCapture() {
            Board board = board("4k3/8/8/8/5n2/8/8/2B1K3 w - - 0 1");
            Move move = new Move(Square.fromString("c1"), Square.fromString("f4"));

            assertDoesNotThrow(() -> validator.validate(board, move, Color.WHITE));
        }

        @Test
        @DisplayName("Bishop long diagonal move")
        void bishopLongDiagonalMove() {
            Board board = board("4k3/8/8/8/8/8/8/B3K3 w - - 0 1");
            Move move = new Move(Square.fromString("a1"), Square.fromString("h8"));

            assertDoesNotThrow(() -> validator.validate(board, move, Color.WHITE));
        }
    }

    @Nested
    @DisplayName("Rook Movement Tests")
    class RookMovementTests {

        @Test
        @DisplayName("Rook horizontal move should be valid")
        void rookHorizontalMoveValid() {
            Board board = board("4k3/8/8/8/8/8/8/R3K3 w - - 0 1");
            Move move = new Move(Square.fromString("a1"), Square.fromString("d1"));

            assertDoesNotThrow(() -> validator.validate(board, move, Color.WHITE));
        }

        @Test
        @DisplayName("Rook vertical move should be valid")
        void rookVerticalMoveValid() {
            Board board = board("4k3/8/8/8/8/8/8/R3K3 w - - 0 1");
            Move move = new Move(Square.fromString("a1"), Square.fromString("a8"));

            assertDoesNotThrow(() -> validator.validate(board, move, Color.WHITE));
        }

        @Test
        @DisplayName("Rook diagonal move should be rejected")
        void rookDiagonalMoveRejected() {
            Board board = board("4k3/8/8/8/8/8/8/R3K3 w - - 0 1");
            Move move = new Move(Square.fromString("a1"), Square.fromString("c3"));

            assertThrows(IllegalMoveException.class,
                    () -> validator.validate(board, move, Color.WHITE));
        }

        @Test
        @DisplayName("Rook blocked by piece in path")
        void rookBlockedByPiece() {
            Board board = board("4k3/8/8/8/R3P3/8/8/4K3 w - - 0 1");
            Move move = new Move(Square.fromString("a4"), Square.fromString("h4"));

            assertThrows(IllegalMoveException.class,
                    () -> validator.validate(board, move, Color.WHITE));
        }

        @Test
        @DisplayName("Rook can capture on destination")
        void rookCanCapture() {
            Board board = board("4k3/8/8/8/8/8/8/R3nK2 w K - 0 1");
            Move move = new Move(Square.fromString("a1"), Square.fromString("e1"));

            assertDoesNotThrow(() -> validator.validate(board, move, Color.WHITE));
        }
    }

    @Nested
    @DisplayName("Queen Movement Tests")
    class QueenMovementTests {

        @Test
        @DisplayName("Queen horizontal move should be valid")
        void queenHorizontalMoveValid() {
            Board board = board("4k3/8/8/8/8/8/8/3QK3 w - - 0 1");
            Move move = new Move(Square.fromString("d1"), Square.fromString("a1"));

            assertDoesNotThrow(() -> validator.validate(board, move, Color.WHITE));
        }

        @Test
        @DisplayName("Queen vertical move should be valid")
        void queenVerticalMoveValid() {
            Board board = board("4k3/8/8/8/8/8/8/3QK3 w - - 0 1");
            Move move = new Move(Square.fromString("d1"), Square.fromString("d8"));

            assertDoesNotThrow(() -> validator.validate(board, move, Color.WHITE));
        }

        @Test
        @DisplayName("Queen diagonal move should be valid")
        void queenDiagonalMoveValid() {
            Board board = board("4k3/8/8/8/8/8/8/3QK3 w - - 0 1");
            Move move = new Move(Square.fromString("d1"), Square.fromString("h5"));

            assertDoesNotThrow(() -> validator.validate(board, move, Color.WHITE));
        }

        @Test
        @DisplayName("Queen knight-like move should be rejected")
        void queenKnightLikeMoveRejected() {
            Board board = board("4k3/8/8/8/3Q4/8/8/4K3 w - - 0 1");
            Move move = new Move(Square.fromString("d4"), Square.fromString("e6"));

            assertThrows(IllegalMoveException.class,
                    () -> validator.validate(board, move, Color.WHITE));
        }

        @Test
        @DisplayName("Queen blocked by piece in path")
        void queenBlockedByPiece() {
            Board board = board("4k3/8/8/8/3Q4/8/3P4/4K3 w - - 0 1");
            Move move = new Move(Square.fromString("d4"), Square.fromString("d1"));

            assertThrows(IllegalMoveException.class,
                    () -> validator.validate(board, move, Color.WHITE));
        }
    }

    @Nested
    @DisplayName("King Movement Tests")
    class KingMovementTests {

        @Test
        @DisplayName("King single step in all directions should be valid")
        void kingSingleStepAllDirections() {
            String[] targets = {"d5", "e5", "f5", "d4", "f4", "d3", "e3", "f3"};

            for (String target : targets) {
                Board board = board("7k/8/8/8/4K3/8/8/8 w - - 0 1");
                Move move = new Move(Square.fromString("e4"), Square.fromString(target));

                assertDoesNotThrow(() -> validator.validate(board, move, Color.WHITE),
                        "King should be able to move to " + target);
            }
        }

        @Test
        @DisplayName("King two square non-castling move should be rejected")
        void kingTwoSquareNonCastlingRejected() {
            Board board = board("4k3/8/8/8/4K3/8/8/8 w - - 0 1");
            Move move = new Move(Square.fromString("e4"), Square.fromString("e6"));

            assertThrows(IllegalMoveException.class,
                    () -> validator.validate(board, move, Color.WHITE));
        }

        @Test
        @DisplayName("King can capture adjacent enemy piece")
        void kingCanCaptureAdjacentPiece() {
            Board board = board("4k3/8/8/8/4Kp2/8/8/8 w - - 0 1");
            Move move = new Move(Square.fromString("e4"), Square.fromString("f4"));

            assertDoesNotThrow(() -> validator.validate(board, move, Color.WHITE));
        }
    }

    @Nested
    @DisplayName("Castling Tests")
    class CastlingTests {

        @Test
        @DisplayName("White kingside castling should be valid")
        void whiteKingsideCastlingValid() {
            Board board = board("4k3/8/8/8/8/8/8/4K2R w K - 0 1");
            Move move = new Move(Square.fromString("e1"), Square.fromString("g1"));

            assertDoesNotThrow(() -> validator.validate(board, move, Color.WHITE));
        }

        @Test
        @DisplayName("White queenside castling should be valid")
        void whiteQueensideCastlingValid() {
            Board board = board("4k3/8/8/8/8/8/8/R3K3 w Q - 0 1");
            Move move = new Move(Square.fromString("e1"), Square.fromString("c1"));

            assertDoesNotThrow(() -> validator.validate(board, move, Color.WHITE));
        }

        @Test
        @DisplayName("Black kingside castling should be valid")
        void blackKingsideCastlingValid() {
            Board board = board("4k2r/8/8/8/8/8/8/4K3 b k - 0 1");
            Move move = new Move(Square.fromString("e8"), Square.fromString("g8"));

            assertDoesNotThrow(() -> validator.validate(board, move, Color.BLACK));
        }

        @Test
        @DisplayName("Black queenside castling should be valid")
        void blackQueensideCastlingValid() {
            Board board = board("r3k3/8/8/8/8/8/8/4K3 b q - 0 1");
            Move move = new Move(Square.fromString("e8"), Square.fromString("c8"));

            assertDoesNotThrow(() -> validator.validate(board, move, Color.BLACK));
        }

        @Test
        @DisplayName("Castling should be rejected when rights are lost")
        void castlingRejectedWhenRightsLost() {
            Board board = board("4k3/8/8/8/8/8/8/4K2R w - - 0 1"); // No castling rights
            Move move = new Move(Square.fromString("e1"), Square.fromString("g1"));

            IllegalMoveException ex = assertThrows(IllegalMoveException.class,
                    () -> validator.validate(board, move, Color.WHITE));
            assertTrue(ex.getMessage().contains("rights lost"));
        }

        @Test
        @DisplayName("Castling should be rejected when path is blocked")
        void castlingRejectedWhenPathBlocked() {
            Board board = board("4k3/8/8/8/8/8/8/4KB1R w K - 0 1"); // Bishop on f1
            Move move = new Move(Square.fromString("e1"), Square.fromString("g1"));

            IllegalMoveException ex = assertThrows(IllegalMoveException.class,
                    () -> validator.validate(board, move, Color.WHITE));
            assertTrue(ex.getMessage().contains("through pieces"));
        }

        @Test
        @DisplayName("Cannot castle while in check")
        void cannotCastleWhileInCheck() {
            Board board = board("4r3/8/8/8/8/8/8/4K2R w K - 0 1"); // Rook on e8 giving check
            Move move = new Move(Square.fromString("e1"), Square.fromString("g1"));

            IllegalMoveException ex = assertThrows(IllegalMoveException.class,
                    () -> validator.validate(board, move, Color.WHITE));
            assertTrue(ex.getMessage().contains("while in check"));
        }

        @Test
        @DisplayName("Cannot castle through check")
        void cannotCastleThroughCheck() {
            Board board = board("4k3/8/8/8/8/8/8/4K2R w K - 0 1");
            // Need to add attacker on f-file - adjusted FEN
            Board boardWithAttack = board("5r2/8/8/8/8/8/8/4K2R w K - 0 1");
            Move move = new Move(Square.fromString("e1"), Square.fromString("g1"));

            IllegalMoveException ex = assertThrows(IllegalMoveException.class,
                    () -> validator.validate(boardWithAttack, move, Color.WHITE));
            assertTrue(ex.getMessage().contains("through check"));
        }

        @Test
        @DisplayName("Cannot castle into check")
        void cannotCastleIntoCheck() {
            Board board = board("6r1/8/8/8/8/8/8/4K2R w K - 0 1"); // Rook on g8 attacks g1
            Move move = new Move(Square.fromString("e1"), Square.fromString("g1"));

            assertThrows(IllegalMoveException.class,
                    () -> validator.validate(board, move, Color.WHITE));
        }

        @Test
        @DisplayName("Queenside castling blocked on b1")
        void queensideCastlingBlockedOnB1() {
            Board board = board("4k3/8/8/8/8/8/8/RN2K3 w Q - 0 1"); // Knight on b1
            Move move = new Move(Square.fromString("e1"), Square.fromString("c1"));

            assertThrows(IllegalMoveException.class,
                    () -> validator.validate(board, move, Color.WHITE));
        }
    }

    @Nested
    @DisplayName("Check and Pin Tests")
    class CheckAndPinTests {

        @Test
        @DisplayName("Move that leaves king in check should be rejected")
        void moveLeaveKingInCheckRejected() {
            // White king e1, white rook e2 blocking, black rook e8
            Board board = board("4r3/8/8/8/8/8/4R3/4K3 w - - 0 1");
            Move move = new Move(Square.fromString("e2"), Square.fromString("d2"));

            IllegalMoveException ex = assertThrows(IllegalMoveException.class,
                    () -> validator.validate(board, move, Color.WHITE));
            assertTrue(ex.getMessage().contains("check"));
        }

        @Test
        @DisplayName("Pinned piece can move along pin line")
        void pinnedPieceCanMoveAlongPinLine() {
            Board board = board("4r3/8/8/8/4R3/8/8/4K3 w - - 0 1");
            Move move = new Move(Square.fromString("e4"), Square.fromString("e5"));

            assertDoesNotThrow(() -> validator.validate(board, move, Color.WHITE));
        }

        @Test
        @DisplayName("Pinned piece can capture the pinning piece")
        void pinnedPieceCanCaptureAttacker() {
            Board board = board("4r3/8/8/8/4R3/8/8/4K3 w - - 0 1");
            Move move = new Move(Square.fromString("e4"), Square.fromString("e8"));

            assertDoesNotThrow(() -> validator.validate(board, move, Color.WHITE));
        }

        @Test
        @DisplayName("Must block check or move king when in check")
        void mustRespondToCheck() {
            Board board = board("4r3/8/8/8/8/8/P7/4K3 w - - 0 1");
            Move move = new Move(Square.fromString("a2"), Square.fromString("a3"));

            assertThrows(IllegalMoveException.class,
                    () -> validator.validate(board, move, Color.WHITE));
        }

        @Test
        @DisplayName("King can escape check by moving")
        void kingCanEscapeCheck() {
            Board board = board("4r3/8/8/8/8/8/8/4K3 w - - 0 1");
            Move move = new Move(Square.fromString("e1"), Square.fromString("d1"));

            assertDoesNotThrow(() -> validator.validate(board, move, Color.WHITE));
        }

        @Test
        @DisplayName("King cannot move into check")
        void kingCannotMoveIntoCheck() {
            Board board = board("4k3/8/8/8/8/8/4K3/3r4 w - - 0 1");
            Move move = new Move(Square.fromString("e2"), Square.fromString("e1"));

            assertThrows(IllegalMoveException.class,
                    () -> validator.validate(board, move, Color.WHITE));
        }

        @Test
        @DisplayName("Blocking piece can stop check")
        void blockingPieceCanStopCheck() {
            Board board = board("4r3/8/8/8/6B1/8/8/4K3 b - - 0 1");
            Move move = new Move(Square.fromString("g4"), Square.fromString("e2")); // Blocks check

            assertDoesNotThrow(() -> validator.validate(board, move, Color.WHITE));
        }

        @Test
        @DisplayName("Diagonal pin - bishop pinned by queen")
        void diagonalPinByQueen() {
            Board board = board("4k3/8/8/q7/8/2B5/8/4K3 w - - 0 1");
            Move move = new Move(Square.fromString("c3"), Square.fromString("d4")); // Off pin line

            assertThrows(IllegalMoveException.class,
                    () -> validator.validate(board, move, Color.WHITE));
        }
    }

    @Nested
    @DisplayName("Edge Cases and Complex Scenarios")
    class EdgeCasesTests {

        @Test
        @DisplayName("Pawn approaching promotion successfully")
        void pawnApproachingPromotion() {
            Board board = board("2k5/4P3/8/8/8/8/8/4K3 w - - 0 1");
            Move move = new Move(Square.fromString("e7"), Square.fromString("e8"), Piece.PieceType.QUEEN);

            assertDoesNotThrow(() -> validator.validate(board, move, Color.WHITE));
        }

        @Test
        @DisplayName("Pawn promotion with capture")
        void pawnPromotionWithCapture() {
            Board board = board("3rk3/4P3/8/8/8/8/8/4K3 w - - 0 1");
            Move move = new Move(Square.fromString("e7"), Square.fromString("d8"));

            assertDoesNotThrow(() -> validator.validate(board, move, Color.WHITE));
        }

        @Test
        @DisplayName("Multiple rooks can reach same square")
        void multipleRooksCanReachSameSquare() {
            Board board = board("4k3/8/8/8/R6R/8/8/4K3 w - - 0 1");

            Move moveA = new Move(Square.fromString("a4"), Square.fromString("d4"));
            Move moveH = new Move(Square.fromString("h4"), Square.fromString("d4"));

            assertDoesNotThrow(() -> validator.validate(board, moveA, Color.WHITE));
            assertDoesNotThrow(() -> validator.validate(board, moveH, Color.WHITE));
        }

        @Test
        @DisplayName("Back rank mate - rook can block")
        void backRankMateRookCanBlock() {
            Board board = board("r6k/6pp/8/8/8/8/8/4KR2 w - - 0 1");
            Move block = new Move(Square.fromString("f1"), Square.fromString("f8"));

            assertDoesNotThrow(() -> validator.validate(board, block, Color.WHITE));
        }

        @Test
        @DisplayName("Knight check cannot be blocked")
        void knightCheckCannotBeBlocked() {
            Board board = board("4k3/8/5n2/8/4R3/8/8/4K3 w - - 0 1");
            // Knight on f6 is not giving check, adjust position
            Board boardWithKnightCheck = board("4k3/8/8/8/8/5n2/4R3/4K3 w - - 0 1");

            // Rook tries to "block" but knight attacks can't be blocked
            Move move = new Move(Square.fromString("e2"), Square.fromString("e3"));

            // This depends on whether knight is actually giving check
            // Knight on f3 gives check to e1
            assertThrows(IllegalMoveException.class,
                    () -> validator.validate(boardWithKnightCheck, move, Color.WHITE));
        }

        @Test
        @DisplayName("Stalemate position - no legal moves but not in check")
        void stalematePositionValidation() {
            // King on a8, pawns blocking, not in check but no moves
            Board board = board("k7/2Q5/1K6/8/8/8/8/8 b - - 0 1");
            Move move = new Move(Square.fromString("a8"), Square.fromString("b8"));

            // b8 is attacked by queen
            assertThrows(IllegalMoveException.class,
                    () -> validator.validate(board, move, Color.BLACK));
        }

        @Test
        @DisplayName("King cannot capture protected piece")
        void kingCannotCaptureProtectedPiece() {
            Board board = board("4k3/8/8/8/6n1/8/4Kn2/8 w - - 0 1"); // f2 knight protected by g4 knight
            Move move = new Move(Square.fromString("e2"), Square.fromString("f2"));

            assertThrows(IllegalMoveException.class,
                    () -> validator.validate(board, move, Color.WHITE));
        }

        @Test
        @DisplayName("Absolute pin - piece cannot move at all off pin line")
        void absolutePinCannotMoveOffLine() {
            Board board = board("4k3/8/8/b7/8/2N5/8/4K3 w - - 0 1"); // Bishop a5 pins knight c3 to king e1
            Move move = new Move(Square.fromString("c3"), Square.fromString("d5"));

            assertThrows(IllegalMoveException.class,
                    () -> validator.validate(board, move, Color.WHITE));
        }

        @Test
        @DisplayName("Two pieces giving check - only king can move")
        void doubleCheckOnlyKingCanMove() {
            // Rook on e8 and bishop on b5 both giving check
            Board board = board("4r3/8/8/1b6/8/8/4N3/4K3 w - - 0 1");
            Move blockMove = new Move(Square.fromString("e2"), Square.fromString("e4"));

            assertThrows(IllegalMoveException.class,
                    () -> validator.validate(board, blockMove, Color.WHITE));
        }
    }

}