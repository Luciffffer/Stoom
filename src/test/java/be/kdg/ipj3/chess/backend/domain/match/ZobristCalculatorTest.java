package be.kdg.ipj3.chess.backend.domain.match;

import be.kdg.ipj3.chess.backend.domain.match.board.Board;
import be.kdg.ipj3.chess.backend.domain.match.board.Move;
import be.kdg.ipj3.chess.backend.domain.match.board.Square;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class ZobristCalculatorTest {

    @Nested
    @DisplayName("Basic Hash Properties")
    class BasicHashProperties {

        @Test
        @DisplayName("Should generate different hashes for different positions")
        void shouldGenerateDifferentHashesForDifferentPositions() {
            Board board1 = Board.initialPosition();
            Board board2 = Board.initialPosition();
            board2 = board2.apply(new Move(Square.E2, Square.E4)); // Move white pawn

            long hash1 = ZobristCalculator.calculate(board1);
            long hash2 = ZobristCalculator.calculate(board2);

            assertNotEquals(hash1, hash2);
        }

        @Test
        @DisplayName("Should generate same hash for identical positions")
        void shouldGenerateSameHashForIdenticalPositions() {
            Board board1 = Board.initialPosition();
            Board board2 = Board.initialPosition();

            long hash1 = ZobristCalculator.calculate(board1);
            long hash2 = ZobristCalculator.calculate(board2);

            assertEquals(hash1, hash2);
        }

        @Test
        @DisplayName("Should generate consistent hashes for same position")
        void shouldGenerateConsistentHashes() {
            Board board = Board.initialPosition();

            long hash1 = ZobristCalculator.calculate(board);
            long hash2 = ZobristCalculator.calculate(board);
            long hash3 = ZobristCalculator.calculate(board);

            assertEquals(hash1, hash2);
            assertEquals(hash2, hash3);
        }
    }

    @Nested
    @DisplayName("Piece Movement")
    class PieceMovement {

        @Test
        @DisplayName("Should change hash when piece moves")
        void shouldChangeHashWhenPieceMoves() {
            Board board = Board.initialPosition();
            long initialHash = ZobristCalculator.calculate(board);

            board = board.apply(new Move(Square.E2, Square.E4));
            long afterMoveHash = ZobristCalculator.calculate(board);

            assertNotEquals(initialHash, afterMoveHash);
        }

        @Test
        @DisplayName("Should change hash when piece is captured")
        void shouldChangeHashWhenPieceCaptured() {
            Board board = Board.initialPosition();
            board = board.apply(new Move(Square.E2, Square.E4));
            board = board.apply(new Move(Square.D7, Square.D5));
            long beforeCapture = ZobristCalculator.calculate(board);

            board = board.apply(new Move(Square.E4, Square.D5)); // Capture
            long afterCapture = ZobristCalculator.calculate(board);

            assertNotEquals(beforeCapture, afterCapture);
        }
    }

    @Nested
    @DisplayName("Side to Move")
    class SideToMove {

        @Test
        @DisplayName("Should change hash when turn changes")
        void shouldChangeHashWhenTurnChanges() {
            Board boardWhiteToMove = Board.initialPosition();
            long whiteToMoveHash = ZobristCalculator.calculate(boardWhiteToMove);

            boardWhiteToMove = boardWhiteToMove.apply(new Move(Square.E2, Square.E4));
            long blackToMoveHash = ZobristCalculator.calculate(boardWhiteToMove);

            assertNotEquals(whiteToMoveHash, blackToMoveHash);
        }

        @Test
        @DisplayName("Should differ only by side-to-move key for same position")
        void shouldDifferBySideToMoveKey() {
            Board board1 = Board.initialPosition();
            board1 = board1.apply(new Move(Square.E2, Square.E4));
            board1 = board1.apply(new Move(Square.E7, Square.E5));

            Board board2 = Board.initialPosition();
            board2 = board2.apply(new Move(Square.E2, Square.E4));
            board2 = board2.apply(new Move(Square.E7, Square.E5));

            long hash1 = ZobristCalculator.calculate(board1);
            long hash2 = ZobristCalculator.calculate(board2);

            assertEquals(hash1, hash2); // Same position, same turn
        }
    }

    @Nested
    @DisplayName("Castling Rights")
    class CastlingRights {

        @Test
        @DisplayName("Should change hash when castling rights lost")
        void shouldChangeHashWhenCastlingRightsLost() {
            Board board = Board.initialPosition();
            long initialHash = ZobristCalculator.calculate(board);

            board = board.apply(new Move(Square.E1, Square.E2)); // King moves, loses castling
            long afterKingMove = ZobristCalculator.calculate(board);

            assertNotEquals(initialHash, afterKingMove);
        }

        @Test
        @DisplayName("Should change hash when rook moves")
        void shouldChangeHashWhenRookMoves() {
            Board board = Board.initialPosition();
            long initialHash = ZobristCalculator.calculate(board);

            board = board.apply(new Move(Square.H1, Square.H2)); // Rook moves
            long afterRookMove = ZobristCalculator.calculate(board);

            assertNotEquals(initialHash, afterRookMove);
        }
    }

    @Nested
    @DisplayName("En Passant")
    class EnPassant {

        @Test
        @DisplayName("Should change hash when en passant target appears")
        void shouldChangeHashWhenEnPassantTargetAppears() {
            Board board = Board.initialPosition();
            long beforePawnMove = ZobristCalculator.calculate(board);

            board = board.apply(new Move(Square.E2, Square.E4)); // Creates e.p. target
            long afterPawnMove = ZobristCalculator.calculate(board);

            assertNotEquals(beforePawnMove, afterPawnMove);
        }

        @Test
        @DisplayName("Should change hash when en passant target disappears")
        void shouldChangeHashWhenEnPassantTargetDisappears() {
            Board board = Board.initialPosition();
            board = board.apply(new Move(Square.E2, Square.E4)); // Creates e.p. target
            long withEnPassant = ZobristCalculator.calculate(board);

            board = board.apply(new Move(Square.A7, Square.A6)); // E.p. target expires
            long withoutEnPassant = ZobristCalculator.calculate(board);

            assertNotEquals(withEnPassant, withoutEnPassant);
        }

        @Test
        @DisplayName("Should differ for different en passant files")
        void shouldDifferForDifferentEnPassantFiles() {
            Board board1 = Board.initialPosition();
            board1 = board1.apply(new Move(Square.E2, Square.E4)); // e-file e.p.
            long hash1 = ZobristCalculator.calculate(board1);

            Board board2 = Board.initialPosition();
            board2 = board2.apply(new Move(Square.D2, Square.D4)); // d-file e.p.
            long hash2 = ZobristCalculator.calculate(board2);

            assertNotEquals(hash1, hash2);
        }
    }

    @Nested
    @DisplayName("Position Transposition")
    class PositionTransposition {

        @Test
        @DisplayName("Should generate same hash for transposed position via different move orders")
        void shouldGenerateSameHashForTransposition() {
            // Path 1: 1.Nc3 Nc6 2.Nf3 Nf6
            Board board1 = Board.initialPosition();
            board1 = board1.apply(new Move(Square.B1, Square.C3));
            board1 = board1.apply(new Move(Square.B8, Square.C6));
            board1 = board1.apply(new Move(Square.G1, Square.F3));
            board1 = board1.apply(new Move(Square.G8, Square.F6));

            // Path 2: 1.Nf3 Nf6 2.Nc3 Nc6
            Board board2 = Board.initialPosition();
            board2 = board2.apply(new Move(Square.G1, Square.F3));
            board2 = board2.apply(new Move(Square.B8, Square.C6));
            board2 = board2.apply(new Move(Square.B1, Square.C3));
            board2 = board2.apply(new Move(Square.G8, Square.F6));

            long hash1 = ZobristCalculator.calculate(board1);
            long hash2 = ZobristCalculator.calculate(board2);

            assertEquals(hash1, hash2);
        }
    }

    @Nested
    @DisplayName("Hash Distribution")
    class HashDistribution {

        @Test
        @DisplayName("Should generate non-zero hashes")
        void shouldGenerateNonZeroHashes() {
            Board board = Board.initialPosition();
            long hash = ZobristCalculator.calculate(board);

            assertNotEquals(0L, hash);
        }

        @Test
        @DisplayName("Should generate widely distributed hashes")
        void shouldGenerateDistributedHashes() {
            Board board = Board.initialPosition();
            long hash1 = ZobristCalculator.calculate(board);

            board = board.apply(new Move(Square.E2, Square.E4));
            long hash2 = ZobristCalculator.calculate(board);

            // Hashes should differ significantly (Hamming distance check)
            long xor = hash1 ^ hash2;
            int bitDifference = Long.bitCount(xor);

            assertTrue(bitDifference > 10, "Hashes should differ in many bits");
        }
    }

}