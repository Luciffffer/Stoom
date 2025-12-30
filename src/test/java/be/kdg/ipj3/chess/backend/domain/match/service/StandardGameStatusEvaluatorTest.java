package be.kdg.ipj3.chess.backend.domain.match.service;

import be.kdg.ipj3.chess.backend.domain.match.board.Board;
import be.kdg.ipj3.chess.backend.domain.match.board.Color;
import be.kdg.ipj3.chess.backend.domain.match.board.FENParser;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class StandardGameStatusEvaluatorTest {

    private StandardGameStatusEvaluator evaluator;

    private Board board(String fen) {
        return FENParser.parse(fen);
    }

    @BeforeEach
    void setUp() {
        PieceMoveValidator pieceRules = new PieceMoveValidator();
        AttackDetectionService attackDetector = new AttackDetectionService(pieceRules);
        MoveValidator validator = new StandardMoveValidator(pieceRules, attackDetector);
        evaluator = new StandardGameStatusEvaluator(validator, attackDetector);
    }

    @Nested
    @DisplayName("Checkmate Detection Tests")
    class CheckmateDetectionTests {

        @Test
        @DisplayName("Should detect back rank checkmate")
        void shouldDetectBackRankCheckmate() {
            // Black rook on a1 giving checkmate to white king on e1
            Board board = board("4k3/8/8/8/8/8/3PPPPP/r3K3 b - - 0 1");
            GameStatusEvaluator.BoardState state = evaluator.evaluate(board, Color.WHITE);

            assertEquals(GameStatusEvaluator.BoardState.CHECKMATE, state);
        }

        @Test
        @DisplayName("Should detect fool's mate")
        void shouldDetectFoolsMate() {
            // Classic fool's mate position
            Board board = board("rnb1kbnr/pppp1ppp/8/4p3/6Pq/5P2/PPPPP2P/RNBQKBNR w KQkq - 1 3");
            GameStatusEvaluator.BoardState state = evaluator.evaluate(board, Color.WHITE);

            assertEquals(GameStatusEvaluator.BoardState.CHECKMATE, state);
        }

        @Test
        @DisplayName("Should detect scholar's mate")
        void shouldDetectScholarsMate() {
            // Scholar's mate position
            Board board = board("r1bqkb1r/pppp1Qpp/2n2n2/4p3/2B1P3/8/PPPP1PPP/RNB1K1NR b KQkq - 0 4");
            GameStatusEvaluator.BoardState state = evaluator.evaluate(board, Color.BLACK);

            assertEquals(GameStatusEvaluator.BoardState.CHECKMATE, state);
        }

        @Test
        @DisplayName("Should detect smothered mate")
        void shouldDetectSmotheredMate() {
            // Knight on f7 giving smothered mate to king on h8
            Board board = board("5rkr/4Nppp/8/8/8/8/8/4K3 b - - 0 1");
            GameStatusEvaluator.BoardState state = evaluator.evaluate(board, Color.BLACK);

            assertEquals(GameStatusEvaluator.BoardState.CHECKMATE, state);
        }

        @Test
        @DisplayName("Should detect queen and king checkmate")
        void shouldDetectQueenAndKingMate() {
            Board board = board("6k1/6Q1/5K2/8/8/8/8/8 b - - 0 1");
            GameStatusEvaluator.BoardState state = evaluator.evaluate(board, Color.BLACK);

            assertEquals(GameStatusEvaluator.BoardState.CHECKMATE, state);
        }

        @Test
        @DisplayName("Should detect two rooks checkmate")
        void shouldDetectTwoRooksMate() {
            Board board = board("5Rk1/5R2/8/8/8/8/8/4K3 b - - 0 1");
            GameStatusEvaluator.BoardState state = evaluator.evaluate(board, Color.BLACK);

            assertEquals(GameStatusEvaluator.BoardState.CHECKMATE, state);
        }

        @Test
        @DisplayName("Should detect checkmate with bishop and knight")
        void shouldDetectBishopKnightMate() {
            Board board = board("7k/8/4B1NK/8/8/8/8/8 b - - 0 1");
            GameStatusEvaluator.BoardState state = evaluator.evaluate(board, Color.BLACK);

            assertEquals(GameStatusEvaluator.BoardState.CHECKMATE, state);
        }

        @Test
        @DisplayName("Should NOT detect checkmate when king can escape")
        void shouldNotDetectCheckmateWhenKingCanEscape() {
            Board board = board("4k3/8/8/8/8/8/8/r3K3 w - - 0 1");
            GameStatusEvaluator.BoardState state = evaluator.evaluate(board, Color.WHITE);

            assertNotEquals(GameStatusEvaluator.BoardState.CHECKMATE, state);
        }

        @Test
        @DisplayName("Should NOT detect checkmate when check can be blocked")
        void shouldNotDetectCheckmateWhenCanBlock() {
            Board board = board("1k2r3/8/8/8/8/3B4/3P1P2/3RKR2 w - - 0 1");
            GameStatusEvaluator.BoardState state = evaluator.evaluate(board, Color.WHITE);

            assertNotEquals(GameStatusEvaluator.BoardState.CHECKMATE, state);
        }

        @Test
        @DisplayName("Should NOT detect checkmate when checking piece can be captured")
        void shouldNotDetectCheckmateWhenCanCapture() {
            Board board = board("4k3/8/8/8/8/8/2NPPP2/r3K3 b - - 0 1");
            GameStatusEvaluator.BoardState state = evaluator.evaluate(board, Color.WHITE);

            assertNotEquals(GameStatusEvaluator.BoardState.CHECKMATE, state);
        }
    }

    @Nested
    @DisplayName("Stalemate Detection Tests")
    class StalemateDetectionTests {

        @Test
        @DisplayName("Should detect basic stalemate")
        void shouldDetectBasicStalemate() {
            Board board = board("k7/2Q5/1K6/8/8/8/8/8 b - - 0 1");
            GameStatusEvaluator.BoardState state = evaluator.evaluate(board, Color.BLACK);

            assertEquals(GameStatusEvaluator.BoardState.STALEMATE, state);
        }

        @Test
        @DisplayName("Should detect stalemate with pawns blocking")
        void shouldDetectStalemateWithPawns() {
            Board board = board("7k/5K1P/6P1/8/8/8/8/8 b - - 0 1");
            GameStatusEvaluator.BoardState state = evaluator.evaluate(board, Color.BLACK);

            assertEquals(GameStatusEvaluator.BoardState.STALEMATE, state);
        }

        @Test
        @DisplayName("Should detect stalemate in corner")
        void shouldDetectStalemateInCorner() {
            Board board = board("k7/1R6/1K6/8/8/8/8/8 b - - 0 1");
            GameStatusEvaluator.BoardState state = evaluator.evaluate(board, Color.BLACK);

            assertEquals(GameStatusEvaluator.BoardState.STALEMATE, state);
        }

        @Test
        @DisplayName("Should detect stalemate with pawn")
        void shouldDetectStalemateWithQueen() {
            Board board = board("5k2/5P2/5K2/8/8/8/8/8 b - - 0 1");
            GameStatusEvaluator.BoardState state = evaluator.evaluate(board, Color.BLACK);

            assertEquals(GameStatusEvaluator.BoardState.STALEMATE, state);
        }

        @Test
        @DisplayName("Should NOT detect stalemate when pawn can move")
        void shouldNotDetectStalemateWhenPawnCanMove() {
            Board board = board("k7/2Q5/1K6/8/8/8/p7/8 b - - 0 1");
            GameStatusEvaluator.BoardState state = evaluator.evaluate(board, Color.BLACK);

            assertNotEquals(GameStatusEvaluator.BoardState.STALEMATE, state);
        }

        @Test
        @DisplayName("Should NOT detect stalemate when king has moves")
        void shouldNotDetectStalemateWhenKingCanMove() {
            Board board = board("k7/3Q4/8/8/8/8/8/6K1 b - - 0 1");
            GameStatusEvaluator.BoardState state = evaluator.evaluate(board, Color.BLACK);

            assertNotEquals(GameStatusEvaluator.BoardState.STALEMATE, state);
        }

        @Test
        @DisplayName("Should NOT detect stalemate when piece can move")
        void shouldNotDetectStalemateWhenPieceCanMove() {
            Board board = board("k7/2Q5/1K6/8/8/8/8/r7 b - - 0 1");
            GameStatusEvaluator.BoardState state = evaluator.evaluate(board, Color.BLACK);

            assertNotEquals(GameStatusEvaluator.BoardState.STALEMATE, state);
        }
    }

    @Nested
    @DisplayName("Insufficient Material Tests")
    class InsufficientMaterialTests {

        @Test
        @DisplayName("Should detect king vs king")
        void shouldDetectKingVsKing() {
            Board board = board("4k3/8/8/8/8/8/8/4K3 w - - 0 1");
            GameStatusEvaluator.BoardState state = evaluator.evaluate(board, Color.WHITE);

            assertEquals(GameStatusEvaluator.BoardState.DRAW_INSUFFICIENT_MATERIAL, state);
        }

        @Test
        @DisplayName("Should detect king and bishop vs king")
        void shouldDetectKingBishopVsKing() {
            Board board = board("4k3/8/8/8/8/8/8/3BK3 w - - 0 1");
            GameStatusEvaluator.BoardState state = evaluator.evaluate(board, Color.WHITE);

            assertEquals(GameStatusEvaluator.BoardState.DRAW_INSUFFICIENT_MATERIAL, state);
        }

        @Test
        @DisplayName("Should detect king and knight vs king")
        void shouldDetectKingKnightVsKing() {
            Board board = board("4k3/8/8/8/8/8/8/3NK3 w - - 0 1");
            GameStatusEvaluator.BoardState state = evaluator.evaluate(board, Color.WHITE);

            assertEquals(GameStatusEvaluator.BoardState.DRAW_INSUFFICIENT_MATERIAL, state);
        }

        @Test
        @DisplayName("Should detect king vs king and bishop")
        void shouldDetectKingVsKingBishop() {
            Board board = board("3bk3/8/8/8/8/8/8/4K3 w - - 0 1");
            GameStatusEvaluator.BoardState state = evaluator.evaluate(board, Color.WHITE);

            assertEquals(GameStatusEvaluator.BoardState.DRAW_INSUFFICIENT_MATERIAL, state);
        }

        @Test
        @DisplayName("Should detect king vs king and knight")
        void shouldDetectKingVsKingKnight() {
            Board board = board("3nk3/8/8/8/8/8/8/4K3 w - - 0 1");
            GameStatusEvaluator.BoardState state = evaluator.evaluate(board, Color.WHITE);

            assertEquals(GameStatusEvaluator.BoardState.DRAW_INSUFFICIENT_MATERIAL, state);
        }

        @Test
        @DisplayName("Should NOT detect insufficient material with pawn")
        void shouldNotDetectInsufficientWithPawn() {
            Board board = board("4k3/8/8/8/8/8/4P3/4K3 w - - 0 1");
            GameStatusEvaluator.BoardState state = evaluator.evaluate(board, Color.WHITE);

            assertNotEquals(GameStatusEvaluator.BoardState.DRAW_INSUFFICIENT_MATERIAL, state);
        }

        @Test
        @DisplayName("Should NOT detect insufficient material with rook")
        void shouldNotDetectInsufficientWithRook() {
            Board board = board("4k3/8/8/8/8/8/8/3RK3 w - - 0 1");
            GameStatusEvaluator.BoardState state = evaluator.evaluate(board, Color.WHITE);

            assertNotEquals(GameStatusEvaluator.BoardState.DRAW_INSUFFICIENT_MATERIAL, state);
        }

        @Test
        @DisplayName("Should NOT detect insufficient material with queen")
        void shouldNotDetectInsufficientWithQueen() {
            Board board = board("4k3/8/8/8/8/8/8/3QK3 w - - 0 1");
            GameStatusEvaluator.BoardState state = evaluator.evaluate(board, Color.WHITE);

            assertNotEquals(GameStatusEvaluator.BoardState.DRAW_INSUFFICIENT_MATERIAL, state);
        }

        @Test
        @DisplayName("Should NOT detect insufficient material with two bishops")
        void shouldNotDetectInsufficientWithTwoBishops() {
            Board board = board("4k3/8/8/8/8/8/8/2BBK3 w - - 0 1");
            GameStatusEvaluator.BoardState state = evaluator.evaluate(board, Color.WHITE);

            assertNotEquals(GameStatusEvaluator.BoardState.DRAW_INSUFFICIENT_MATERIAL, state);
        }

        @Test
        @DisplayName("Should NOT detect insufficient material with two knights")
        void shouldNotDetectInsufficientWithTwoKnights() {
            Board board = board("4k3/8/8/8/8/8/8/2NNK3 w - - 0 1");
            GameStatusEvaluator.BoardState state = evaluator.evaluate(board, Color.WHITE);

            assertNotEquals(GameStatusEvaluator.BoardState.DRAW_INSUFFICIENT_MATERIAL, state);
        }

        @Test
        @DisplayName("Should NOT detect insufficient material with bishop and knight")
        void shouldNotDetectInsufficientWithBishopAndKnight() {
            Board board = board("4k3/8/8/8/8/8/8/2BNK3 w - - 0 1");
            GameStatusEvaluator.BoardState state = evaluator.evaluate(board, Color.WHITE);

            assertNotEquals(GameStatusEvaluator.BoardState.DRAW_INSUFFICIENT_MATERIAL, state);
        }
    }

    @Nested
    @DisplayName("Fifty Move Rule Tests")
    class FiftyMoveRuleTests {

        @Test
        @DisplayName("Should detect fifty move rule at exactly 100 half moves")
        void shouldDetectFiftyMoveRuleAt100() {
            Board board = board("4k3/8/8/8/8/8/5P2/4K3 w - - 100 1");
            GameStatusEvaluator.BoardState state = evaluator.evaluate(board, Color.WHITE);

            assertEquals(GameStatusEvaluator.BoardState.DRAW_FIFTY_MOVE_RULE, state);
        }

        @Test
        @DisplayName("Should detect fifty move rule above 100 half moves")
        void shouldDetectFiftyMoveRuleAbove100() {
            Board board = board("4k3/8/8/8/8/8/5P2/4K3 w - - 150 1");
            GameStatusEvaluator.BoardState state = evaluator.evaluate(board, Color.WHITE);

            assertEquals(GameStatusEvaluator.BoardState.DRAW_FIFTY_MOVE_RULE, state);
        }

        @Test
        @DisplayName("Should NOT detect fifty move rule at 99 half moves")
        void shouldNotDetectFiftyMoveRuleAt99() {
            Board board = board("4k3/8/8/8/8/8/8/4K3 w - - 99 1");
            GameStatusEvaluator.BoardState state = evaluator.evaluate(board, Color.WHITE);

            assertNotEquals(GameStatusEvaluator.BoardState.DRAW_FIFTY_MOVE_RULE, state);
        }

        @Test
        @DisplayName("Should NOT detect fifty move rule at 0 half moves")
        void shouldNotDetectFiftyMoveRuleAtZero() {
            Board board = board("4k3/8/8/8/8/8/8/4K3 w - - 0 1");
            GameStatusEvaluator.BoardState state = evaluator.evaluate(board, Color.WHITE);

            assertNotEquals(GameStatusEvaluator.BoardState.DRAW_FIFTY_MOVE_RULE, state);
        }

        @Test
        @DisplayName("Fifty move rule should take precedence over insufficient material")
        void fiftyMoveRulePrecedence() {
            Board board = board("4k3/8/8/8/8/8/8/4K3 w - - 100 1");
            GameStatusEvaluator.BoardState state = evaluator.evaluate(board, Color.WHITE);

            assertEquals(GameStatusEvaluator.BoardState.DRAW_FIFTY_MOVE_RULE, state);
        }
    }

    @Nested
    @DisplayName("Active Game Tests")
    class ActiveGameTests {

        @Test
        @DisplayName("Should detect active game at starting position")
        void shouldDetectActiveAtStart() {
            Board board = board("rnbqkbnr/pppppppp/8/8/8/8/PPPPPPPP/RNBQKBNR w KQkq - 0 1");
            GameStatusEvaluator.BoardState state = evaluator.evaluate(board, Color.WHITE);

            assertEquals(GameStatusEvaluator.BoardState.ACTIVE, state);
        }

        @Test
        @DisplayName("Should detect active game in middle game")
        void shouldDetectActiveInMiddleGame() {
            Board board = board("r1bqkb1r/pppp1ppp/2n2n2/4p3/2B1P3/5N2/PPPP1PPP/RNBQK2R w KQkq - 4 4");
            GameStatusEvaluator.BoardState state = evaluator.evaluate(board, Color.WHITE);

            assertEquals(GameStatusEvaluator.BoardState.ACTIVE, state);
        }

        @Test
        @DisplayName("Should detect active game when in check but can escape")
        void shouldDetectActiveWhenInCheckButCanEscape() {
            Board board = board("4k3/8/8/8/8/8/8/r3K3 w - - 0 1");
            GameStatusEvaluator.BoardState state = evaluator.evaluate(board, Color.WHITE);

            assertEquals(GameStatusEvaluator.BoardState.ACTIVE, state);
        }

        @Test
        @DisplayName("Should detect active game with many pieces")
        void shouldDetectActiveWithManyPieces() {
            Board board = board("rnbqkbnr/pppppppp/8/8/4P3/8/PPPP1PPP/RNBQKBNR b KQkq e3 0 1");
            GameStatusEvaluator.BoardState state = evaluator.evaluate(board, Color.BLACK);

            assertEquals(GameStatusEvaluator.BoardState.ACTIVE, state);
        }

        @Test
        @DisplayName("Should detect active game in endgame with legal moves")
        void shouldDetectActiveInEndgame() {
            Board board = board("4k3/8/8/8/8/8/4P3/4K3 w - - 0 1");
            GameStatusEvaluator.BoardState state = evaluator.evaluate(board, Color.WHITE);

            assertEquals(GameStatusEvaluator.BoardState.ACTIVE, state);
        }
    }

    @Nested
    @DisplayName("Complex Scenarios")
    class ComplexScenarioTests {

        @Test
        @DisplayName("Should evaluate black's turn correctly after white's move")
        void shouldEvaluateBlackTurnCorrectly() {
            Board board = board("rnbqkbnr/pppppppp/8/8/4P3/8/PPPP1PPP/RNBQKBNR b KQkq e3 0 1");
            GameStatusEvaluator.BoardState state = evaluator.evaluate(board, Color.BLACK);

            assertEquals(GameStatusEvaluator.BoardState.ACTIVE, state);
        }

        @Test
        @DisplayName("Should handle position with many blocked pieces")
        void shouldHandleBlockedPieces() {
            Board board = board("rnbqkbnr/pppppppp/8/8/8/8/PPPPPPPP/RNBQKBNR w KQkq - 0 1");
            GameStatusEvaluator.BoardState state = evaluator.evaluate(board, Color.WHITE);

            assertEquals(GameStatusEvaluator.BoardState.ACTIVE, state);
        }

        @Test
        @DisplayName("Should correctly evaluate position with pinned pieces")
        void shouldEvaluatePinnedPieces() {
            Board board = board("4k3/8/8/b7/8/2N5/8/4K3 w - - 0 1");
            GameStatusEvaluator.BoardState state = evaluator.evaluate(board, Color.WHITE);

            assertEquals(GameStatusEvaluator.BoardState.ACTIVE, state);
        }

        @Test
        @DisplayName("Should detect checkmate even with many pieces on board")
        void shouldDetectCheckmateWithManyPieces() {
            Board board = board("rnb1kbnr/pppp1ppp/8/4p3/6Pq/5P2/PPPPP2P/RNBQKBNR w KQkq - 1 3");
            GameStatusEvaluator.BoardState state = evaluator.evaluate(board, Color.WHITE);

            assertEquals(GameStatusEvaluator.BoardState.CHECKMATE, state);
        }

        @Test
        @DisplayName("Should handle castling rights in evaluation")
        void shouldHandleCastlingRights() {
            Board board = board("r3k2r/8/8/8/8/8/8/R3K2R w KQkq - 0 1");
            GameStatusEvaluator.BoardState state = evaluator.evaluate(board, Color.WHITE);

            assertEquals(GameStatusEvaluator.BoardState.ACTIVE, state);
        }

        @Test
        @DisplayName("Should evaluate both colors correctly from same position")
        void shouldEvaluateBothColors() {
            Board board = board("4k3/8/8/8/8/8/4P3/4K3 w - - 0 1");

            GameStatusEvaluator.BoardState whiteState = evaluator.evaluate(board, Color.WHITE);
            GameStatusEvaluator.BoardState blackState = evaluator.evaluate(board, Color.BLACK);

            assertEquals(GameStatusEvaluator.BoardState.ACTIVE, whiteState);
            assertEquals(GameStatusEvaluator.BoardState.ACTIVE, blackState);
        }

        @Test
        @DisplayName("Should handle en passant square in evaluation")
        void shouldHandleEnPassant() {
            Board board = board("4k3/8/8/3pP3/8/8/8/4K3 w - d6 0 1");
            GameStatusEvaluator.BoardState state = evaluator.evaluate(board, Color.WHITE);

            assertEquals(GameStatusEvaluator.BoardState.ACTIVE, state);
        }
    }

}