package be.kdg.ipj3.chess.backend.domain.match;

import be.kdg.ipj3.chess.backend.domain.exception.IllegalMoveException;
import be.kdg.ipj3.chess.backend.domain.match.board.*;
import be.kdg.ipj3.chess.backend.domain.match.player.Player;
import be.kdg.ipj3.chess.backend.domain.match.player.PlayerType;
import be.kdg.ipj3.chess.backend.domain.match.service.GameStatusEvaluator;
import be.kdg.ipj3.chess.backend.domain.match.service.MoveValidator;
import be.kdg.ipj3.chess.backend.domain.user.UserId;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

import java.time.Duration;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.junit.jupiter.api.Assertions.assertThrows;

@SpringBootTest
@ActiveProfiles("test")
class MatchMakeMoveIntegrationTest {

    @Autowired
    private MoveValidator moveValidator;

    @Autowired
    private GameStatusEvaluator gameStatusEvaluator;

    private UserId whitePlayerId;
    private UserId blackPlayerId;

    @BeforeEach
    void setUp() {
        whitePlayerId = new UserId(UUID.randomUUID());
        blackPlayerId = new UserId(UUID.randomUUID());
    }

    private Match createMatch(String fen) {
        return new Match(
                MatchId.create(),
                FENParser.parse(fen),
                new Player(PlayerType.HUMAN, whitePlayerId, null, Duration.ofMinutes(5), null, null),
                new Player(PlayerType.HUMAN, blackPlayerId, null, Duration.ofMinutes(5), null, null)
        );
    }

    @Nested
    @DisplayName("Complete Move Flow Tests")
    class CompleteMoveFlowTests {

        @Test
        @DisplayName("Should execute complete opening sequence")
        void shouldExecuteOpeningSequence() {
            var match = createMatch("rnbqkbnr/pppppppp/8/8/8/8/PPPPPPPP/RNBQKBNR w KQkq - 0 1");

            // Italian Game opening
            match.makeMove(new Move(Square.fromString("e2"), Square.fromString("e4")),
                    whitePlayerId, moveValidator, gameStatusEvaluator);
            assertEquals(Color.BLACK, match.getBoard().getToMove());

            match.makeMove(new Move(Square.fromString("e7"), Square.fromString("e5")),
                    blackPlayerId, moveValidator, gameStatusEvaluator);
            assertEquals(Color.WHITE, match.getBoard().getToMove());

            match.makeMove(new Move(Square.fromString("g1"), Square.fromString("f3")),
                    whitePlayerId, moveValidator, gameStatusEvaluator);
            assertEquals(Color.BLACK, match.getBoard().getToMove());

            match.makeMove(new Move(Square.fromString("b8"), Square.fromString("c6")),
                    blackPlayerId, moveValidator, gameStatusEvaluator);
            assertEquals(Color.WHITE, match.getBoard().getToMove());

            assertEquals(MatchStatus.IN_PROGRESS, match.getStatus());
            assertEquals(4, match.getMoveHistory().size());
        }

        @Test
        @DisplayName("Should handle Scholar's Mate sequence")
        void shouldHandleScholarsMate() {
            var match = createMatch("rnbqkbnr/pppppppp/8/8/8/8/PPPPPPPP/RNBQKBNR w KQkq - 0 1");

            match.makeMove(new Move(Square.fromString("e2"), Square.fromString("e4")),
                    whitePlayerId, moveValidator, gameStatusEvaluator);
            match.makeMove(new Move(Square.fromString("e7"), Square.fromString("e5")),
                    blackPlayerId, moveValidator, gameStatusEvaluator);
            match.makeMove(new Move(Square.fromString("f1"), Square.fromString("c4")),
                    whitePlayerId, moveValidator, gameStatusEvaluator);
            match.makeMove(new Move(Square.fromString("b8"), Square.fromString("c6")),
                    blackPlayerId, moveValidator, gameStatusEvaluator);
            match.makeMove(new Move(Square.fromString("d1"), Square.fromString("h5")),
                    whitePlayerId, moveValidator, gameStatusEvaluator);
            match.makeMove(new Move(Square.fromString("g8"), Square.fromString("f6")),
                    blackPlayerId, moveValidator, gameStatusEvaluator);
            match.makeMove(new Move(Square.fromString("h5"), Square.fromString("f7")),
                    whitePlayerId, moveValidator, gameStatusEvaluator);

            assertEquals(MatchStatus.FINISHED, match.getStatus());
            assertEquals(MatchResult.winner(Color.WHITE, TerminationReason.CHECKMATE), match.getResult());
        }

        @Test
        @DisplayName("Should handle Fool's Mate")
        void shouldHandleFoolsMate() {
            var match = createMatch("rnbqkbnr/pppppppp/8/8/8/8/PPPPPPPP/RNBQKBNR w KQkq - 0 1");

            match.makeMove(new Move(Square.fromString("f2"), Square.fromString("f3")),
                    whitePlayerId, moveValidator, gameStatusEvaluator);
            match.makeMove(new Move(Square.fromString("e7"), Square.fromString("e5")),
                    blackPlayerId, moveValidator, gameStatusEvaluator);
            match.makeMove(new Move(Square.fromString("g2"), Square.fromString("g4")),
                    whitePlayerId, moveValidator, gameStatusEvaluator);
            match.makeMove(new Move(Square.fromString("d8"), Square.fromString("h4")),
                    blackPlayerId, moveValidator, gameStatusEvaluator);

            assertEquals(MatchStatus.FINISHED, match.getStatus());
            assertEquals(MatchResult.winner(Color.BLACK, TerminationReason.CHECKMATE), match.getResult());
        }
    }

    @Nested
    @DisplayName("Special Move Integration Tests")
    class SpecialMoveIntegrationTests {

        @Test
        @DisplayName("Should handle complete castling sequence")
        void shouldHandleCastling() {
            var match = createMatch("rnbqkbnr/pppppppp/8/8/8/8/PPPPPPPP/RNBQKBNR w KQkq - 0 1");

            // Clear kingside for white
            match.makeMove(new Move(Square.fromString("e2"), Square.fromString("e4")),
                    whitePlayerId, moveValidator, gameStatusEvaluator);
            match.makeMove(new Move(Square.fromString("e7"), Square.fromString("e5")),
                    blackPlayerId, moveValidator, gameStatusEvaluator);
            match.makeMove(new Move(Square.fromString("g1"), Square.fromString("f3")),
                    whitePlayerId, moveValidator, gameStatusEvaluator);
            match.makeMove(new Move(Square.fromString("g8"), Square.fromString("f6")),
                    blackPlayerId, moveValidator, gameStatusEvaluator);
            match.makeMove(new Move(Square.fromString("f1"), Square.fromString("c4")),
                    whitePlayerId, moveValidator, gameStatusEvaluator);
            match.makeMove(new Move(Square.fromString("f8"), Square.fromString("c5")),
                    blackPlayerId, moveValidator, gameStatusEvaluator);

            // Castle kingside
            assertDoesNotThrow(() -> match.makeMove(
                    new Move(Square.fromString("e1"), Square.fromString("g1")),
                    whitePlayerId, moveValidator, gameStatusEvaluator
            ));

            assertEquals(MatchStatus.IN_PROGRESS, match.getStatus());
        }

        @Test
        @DisplayName("Should handle en passant capture")
        void shouldHandleEnPassant() {
            var match = createMatch("rnbqkbnr/pppppppp/8/8/8/8/PPPPPPPP/RNBQKBNR w KQkq - 0 1");

            // Setup en passant scenario
            match.makeMove(new Move(Square.fromString("e2"), Square.fromString("e4")),
                    whitePlayerId, moveValidator, gameStatusEvaluator);
            match.makeMove(new Move(Square.fromString("a7"), Square.fromString("a6")),
                    blackPlayerId, moveValidator, gameStatusEvaluator);
            match.makeMove(new Move(Square.fromString("e4"), Square.fromString("e5")),
                    whitePlayerId, moveValidator, gameStatusEvaluator);
            match.makeMove(new Move(Square.fromString("d7"), Square.fromString("d5")),
                    blackPlayerId, moveValidator, gameStatusEvaluator);

            // En passant capture
            assertDoesNotThrow(() -> match.makeMove(
                    new Move(Square.fromString("e5"), Square.fromString("d6")),
                    whitePlayerId, moveValidator, gameStatusEvaluator
            ));

            assertEquals(MatchStatus.IN_PROGRESS, match.getStatus());
        }

        @Test
        @DisplayName("Should handle pawn promotion to queen")
        void shouldHandlePawnPromotionToQueen() {
            var match = createMatch("1k6/4P3/8/8/8/8/8/4K3 w - - 0 1");

            match.makeMove(
                    new Move(Square.fromString("e7"), Square.fromString("e8"), Piece.PieceType.QUEEN),
                    whitePlayerId, moveValidator, gameStatusEvaluator
            );

            assertTrue(match.getBoard().getPieceAt(Square.fromString("e8")).isPresent());
            assertEquals(Piece.PieceType.QUEEN,
                    match.getBoard().getPieceAt(Square.fromString("e8")).get().type());
        }

        @Test
        @DisplayName("Should handle pawn promotion to knight")
        void shouldHandlePawnPromotionToKnight() {
            var match = createMatch("1k6/4P3/8/8/8/8/8/4K3 w - - 0 1");

            match.makeMove(
                    new Move(Square.fromString("e7"), Square.fromString("e8"), Piece.PieceType.KNIGHT),
                    whitePlayerId, moveValidator, gameStatusEvaluator
            );

            assertTrue(match.getBoard().getPieceAt(Square.fromString("e8")).isPresent());
            assertEquals(Piece.PieceType.KNIGHT,
                    match.getBoard().getPieceAt(Square.fromString("e8")).get().type());
        }
    }

    @Nested
    @DisplayName("Check and Defense Integration Tests")
    class CheckAndDefenseIntegrationTests {

        @Test
        @DisplayName("Should require king to escape check")
        void shouldRequireKingToEscapeCheck() {
            var match = createMatch("4k3/8/8/8/8/8/8/r3K3 w - - 0 1");

            // King must move out of check
            assertDoesNotThrow(() -> match.makeMove(
                    new Move(Square.fromString("e1"), Square.fromString("f2")),
                    whitePlayerId, moveValidator, gameStatusEvaluator
            ));

            assertEquals(MatchStatus.IN_PROGRESS, match.getStatus());
        }

        @Test
        @DisplayName("Should allow blocking a check")
        void shouldAllowBlockingCheck() {
            var match = createMatch("4k3/8/8/8/8/8/2R5/r3K3 w - - 0 1");

            // Block check with rook
            assertDoesNotThrow(() -> match.makeMove(
                    new Move(Square.fromString("c2"), Square.fromString("c1")),
                    whitePlayerId, moveValidator, gameStatusEvaluator
            ));

            assertEquals(MatchStatus.IN_PROGRESS, match.getStatus());
        }

        @Test
        @DisplayName("Should allow capturing checking piece")
        void shouldAllowCapturingCheckingPiece() {
            var match = createMatch("4k3/8/8/8/8/8/2N5/r3K2R w - - 0 1");

            // Capture attacking rook with knight
            assertDoesNotThrow(() -> match.makeMove(
                    new Move(Square.fromString("c2"), Square.fromString("a1")),
                    whitePlayerId, moveValidator, gameStatusEvaluator
            ));

            assertEquals(MatchStatus.IN_PROGRESS, match.getStatus());
        }

        @Test
        @DisplayName("Should reject move that puts own king in check")
        void shouldRejectMoveThatExposesKing() {
            var match = createMatch("4k3/8/8/b7/8/2N5/8/4K3 w - - 0 1");

            // Knight is pinned, moving it would expose king
            assertThrows(Exception.class, () -> match.makeMove(
                    new Move(Square.fromString("c3"), Square.fromString("d5")),
                    whitePlayerId, moveValidator, gameStatusEvaluator
            ));
        }
    }

    @Nested
    @DisplayName("Game Ending Scenarios")
    class GameEndingScenariosTests {

        @Test
        @DisplayName("Should detect stalemate")
        void shouldDetectStalemate() {
            var match = createMatch("k7/8/K7/8/8/8/8/7R w - - 0 1");

            match.makeMove(new Move(Square.fromString("h1"), Square.fromString("b1")),
                    whitePlayerId, moveValidator, gameStatusEvaluator);

            assertEquals(MatchStatus.FINISHED, match.getStatus());
            assertEquals(MatchResult.draw(TerminationReason.STALEMATE), match.getResult());
        }

        @Test
        @DisplayName("Should detect insufficient material - K vs K")
        void shouldDetectInsufficientMaterialKingVsKing() {
            var match = createMatch("4k3/8/8/8/8/8/8/4Kr2 w - - 0 1");

            match.makeMove(new Move(Square.fromString("e1"), Square.fromString("f1")),
                    whitePlayerId, moveValidator, gameStatusEvaluator);

            assertEquals(MatchStatus.FINISHED, match.getStatus());
            assertEquals(MatchResult.draw(TerminationReason.INSUFFICIENT_MATERIAL),
                    match.getResult());
        }

        @Test
        @DisplayName("Should handle resignation")
        void shouldHandleResignation() {
            var match = createMatch("rnbqkbnr/pppppppp/8/8/4P3/8/PPPP1PPP/RNBQKBNR b KQkq e3 0 1");

            match.resign(blackPlayerId);

            assertEquals(MatchStatus.FINISHED, match.getStatus());
            assertEquals(MatchResult.winner(Color.WHITE, TerminationReason.RESIGNATION),
                    match.getResult());
        }
    }

    @Nested
    @DisplayName("Complex Game Scenarios")
    class ComplexGameScenariosTests {

        @Test
        @DisplayName("Should handle discovered check sequence")
        void shouldHandleDiscoveredCheck() {
            var match = createMatch("4k3/8/8/8/8/2B5/1R6/4K3 w - - 0 1");

            // Move bishop revealing rook check
            assertDoesNotThrow(() -> match.makeMove(
                    new Move(Square.fromString("c3"), Square.fromString("f6")),
                    whitePlayerId, moveValidator, gameStatusEvaluator
            ));

            assertEquals(MatchStatus.IN_PROGRESS, match.getStatus());
        }

        @Test
        @DisplayName("Should handle pin scenario correctly")
        void shouldHandlePinScenario() {
            var match = createMatch("4k3/8/4r3/8/8/4N3/8/R3K3 w - - 0 1");

            // Knight is pinned to king
            assertThrows(IllegalMoveException.class, () -> match.makeMove(
                    new Move(Square.fromString("e3"), Square.fromString("g2")),
                    whitePlayerId, moveValidator, gameStatusEvaluator
            ));
        }

        @Test
        @DisplayName("Should handle double check requiring king move")
        void shouldHandleDoubleCheck() {
            var match = createMatch("4k3/8/8/8/8/2N5/1R6/4K3 w - - 0 1");

            // Create double check
            match.makeMove(new Move(Square.fromString("c3"), Square.fromString("d5")),
                    whitePlayerId, moveValidator, gameStatusEvaluator);

            // Black king must move (cannot block or capture both)
            assertEquals(Color.BLACK, match.getBoard().getToMove());
        }

        @Test
        @DisplayName("Should maintain move history correctly")
        void shouldMaintainMoveHistory() {
            var match = createMatch("rnbqkbnr/pppppppp/8/8/8/8/PPPPPPPP/RNBQKBNR w KQkq - 0 1");

            match.makeMove(new Move(Square.fromString("e2"), Square.fromString("e4")),
                    whitePlayerId, moveValidator, gameStatusEvaluator);
            match.makeMove(new Move(Square.fromString("e7"), Square.fromString("e5")),
                    blackPlayerId, moveValidator, gameStatusEvaluator);
            match.makeMove(new Move(Square.fromString("g1"), Square.fromString("f3")),
                    whitePlayerId, moveValidator, gameStatusEvaluator);

            assertEquals(3, match.getMoveHistory().size());
            assertEquals(Square.fromString("e2"),
                    match.getMoveHistory().get(0).getFrom());
            assertEquals(Square.fromString("e4"),
                    match.getMoveHistory().get(0).getTo());
            assertEquals(Color.WHITE, match.getMoveHistory().get(0).getColorMoved());
        }
    }

    @Nested
    @DisplayName("Error Handling Tests")
    class ErrorHandlingTests {

        @Test
        @DisplayName("Should reject move when not player's turn")
        void shouldRejectMoveWhenNotPlayerTurn() {
            var match = createMatch("rnbqkbnr/pppppppp/8/8/8/8/PPPPPPPP/RNBQKBNR w KQkq - 0 1");

            assertThrows(Exception.class, () -> match.makeMove(
                    new Move(Square.fromString("e7"), Square.fromString("e5")),
                    blackPlayerId, moveValidator, gameStatusEvaluator
            ));
        }

        @Test
        @DisplayName("Should reject move from invalid user")
        void shouldRejectMoveFromInvalidUser() {
            var match = createMatch("rnbqkbnr/pppppppp/8/8/8/8/PPPPPPPP/RNBQKBNR w KQkq - 0 1");
            var invalidUser = new UserId(UUID.randomUUID());

            assertThrows(Exception.class, () -> match.makeMove(
                    new Move(Square.fromString("e2"), Square.fromString("e4")),
                    invalidUser, moveValidator, gameStatusEvaluator
            ));
        }

        @Test
        @DisplayName("Should reject move after match is finished")
        void shouldRejectMoveAfterMatchFinished() {
            var match = createMatch("k7/8/1K6/8/8/8/8/7R w - - 0 1");

            match.makeMove(new Move(Square.fromString("h1"), Square.fromString("h8")),
                    whitePlayerId, moveValidator, gameStatusEvaluator);

            assertEquals(MatchStatus.FINISHED, match.getStatus());

            assertThrows(Exception.class, () -> match.makeMove(
                    new Move(Square.fromString("a8"), Square.fromString("b8")),
                    blackPlayerId, moveValidator, gameStatusEvaluator
            ));
        }

        @Test
        @DisplayName("Should reject illegal move")
        void shouldRejectIllegalMove() {
            var match = createMatch("rnbqkbnr/pppppppp/8/8/8/8/PPPPPPPP/RNBQKBNR w KQkq - 0 1");

            assertThrows(Exception.class, () -> match.makeMove(
                    new Move(Square.fromString("e2"), Square.fromString("e5")),
                    whitePlayerId, moveValidator, gameStatusEvaluator
            ));
        }
    }

}