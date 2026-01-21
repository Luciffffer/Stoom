package be.kdg.ipj3.chess.backend.domain.match.board;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class FENGeneratorTest {

    @Test
    void generate_shouldGenerateStandardStartingPosition() {
        String expectedFEN = "rnbqkbnr/pppppppp/8/8/8/8/PPPPPPPP/RNBQKBNR w KQkq - 0 1";
        Board board = FENParser.parse(expectedFEN);

        String generatedFEN = FENGenerator.generate(board);

        assertEquals(expectedFEN, generatedFEN);
    }

    @Test
    void generate_shouldGenerateEmptyBoard() {
        String fen = "8/8/8/8/8/8/8/8 w - - 0 1";
        Board board = FENParser.parse(fen);

        String generatedFEN = FENGenerator.generate(board);

        assertEquals(fen, generatedFEN);
    }

    @Test
    void generate_shouldGenerateActiveColorWhite() {
        String fen = "8/8/8/8/8/8/8/8 w - - 0 1";
        Board board = FENParser.parse(fen);

        String generatedFEN = FENGenerator.generate(board);

        assertTrue(generatedFEN.contains(" w "));
    }

    @Test
    void generate_shouldGenerateActiveColorBlack() {
        String fen = "8/8/8/8/8/8/8/8 b - - 0 1";
        Board board = FENParser.parse(fen);

        String generatedFEN = FENGenerator.generate(board);

        assertTrue(generatedFEN.contains(" b "));
    }

    @Test
    void generate_shouldGenerateAllCastlingRights() {
        String fen = "8/8/8/8/8/8/8/8 w KQkq - 0 1";
        Board board = FENParser.parse(fen);

        String generatedFEN = FENGenerator.generate(board);

        assertTrue(generatedFEN.contains(" KQkq "));
    }

    @Test
    void generate_shouldGeneratePartialCastlingRights() {
        String fen = "8/8/8/8/8/8/8/8 w Kq - 0 1";
        Board board = FENParser.parse(fen);

        String generatedFEN = FENGenerator.generate(board);

        assertTrue(generatedFEN.contains(" Kq "));
    }

    @Test
    void generate_shouldGenerateNoCastlingRights() {
        String fen = "8/8/8/8/8/8/8/8 w - - 0 1";
        Board board = FENParser.parse(fen);

        String generatedFEN = FENGenerator.generate(board);

        assertTrue(generatedFEN.contains(" - "));
    }

    @Test
    void generate_shouldGenerateEnPassantTarget() {
        String fen = "8/8/8/8/8/8/8/8 w - e3 0 1";
        Board board = FENParser.parse(fen);

        String generatedFEN = FENGenerator.generate(board);

        assertTrue(generatedFEN.contains(" e3 "));
    }

    @Test
    void generate_shouldGenerateNoEnPassantTarget() {
        String fen = "8/8/8/8/8/8/8/8 w - - 0 1";
        Board board = FENParser.parse(fen);

        String generatedFEN = FENGenerator.generate(board);

        assertTrue(generatedFEN.matches(".* - \\d+ \\d+$"));
    }

    @Test
    void generate_shouldGenerateHalfMoveClockAndFullMoveNumber() {
        String fen = "8/8/8/8/8/8/8/8 w - - 42 17";
        Board board = FENParser.parse(fen);

        String generatedFEN = FENGenerator.generate(board);

        assertTrue(generatedFEN.endsWith(" 42 17"));
    }

    @Test
    void generate_shouldGeneratePiecePlacementWithMixedPieces() {
        String fen = "r6r/1p4p1/8/8/8/8/1P4P1/R6R w - - 0 1";
        Board board = FENParser.parse(fen);

        String generatedFEN = FENGenerator.generate(board);

        assertEquals(fen, generatedFEN);
    }

    @Test
    void generate_shouldGenerateComplexPosition() {
        String fen = "rnbqkb1r/pp1ppppp/5n2/2p5/4P3/5N2/PPPP1PPP/RNBQKB1R w KQkq c6 0 3";
        Board board = FENParser.parse(fen);

        String generatedFEN = FENGenerator.generate(board);

        assertEquals(fen, generatedFEN);
    }

    @Test
    void generate_shouldRoundTripWithParser() {
        String[] testFENs = {
                "rnbqkbnr/pppppppp/8/8/8/8/PPPPPPPP/RNBQKBNR w KQkq - 0 1",
                "8/8/8/8/8/8/8/8 b - - 50 100",
                "r3k2r/8/8/8/8/8/8/R3K2R w KQkq - 0 1",
                "4k3/8/8/8/4Pp2/8/8/4K3 w - f3 0 1"
        };

        for (String fen : testFENs) {
            Board board = FENParser.parse(fen);
            String generated = FENGenerator.generate(board);
            assertEquals(fen, generated);
        }
    }

}