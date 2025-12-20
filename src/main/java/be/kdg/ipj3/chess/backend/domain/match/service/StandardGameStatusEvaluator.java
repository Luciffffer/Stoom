//package be.kdg.ipj3.chess.backend.domain.match.service;
//
//import be.kdg.ipj3.chess.backend.domain.match.MatchStatus;
//import be.kdg.ipj3.chess.backend.domain.match.board.*;
//import org.springframework.stereotype.Service;
//
//import java.util.ArrayList;
//import java.util.List;
//import java.util.Optional;
//
//import static be.kdg.ipj3.chess.backend.domain.match.board.Piece.PieceType.QUEEN;
//
//@Service
//public class StandardGameStatusEvaluator implements GameStatusEvaluator {
//
//    private final MoveValidator validator;
//
//    public StandardGameStatusEvaluator(MoveValidator validator) {
//        this.validator = validator;
//    }
//
//    @Override
//    public MatchStatus evaluate(Board board, Color nextToMove) {
//        // 1. Check for Insufficient Material (Automatic Draw)
//        if (isInsufficientMaterial(board)) {
//            return MatchStatus.FINISHED;
//        }
//
//        // 2. Check if the player has ANY legal moves
//        boolean hasLegalMoves = hasAtLeastOneLegalMove(board, nextToMove);
//
//        // 3. Determine Status
//        if (hasLegalMoves) {
//            return MatchStatus.IN_PROGRESS;
//        } else {
//            // No moves available. Is the King in check?
//            if (isKingInCheck(board, nextToMove)) {
//                return MatchStatus.CHECKMATE;
//            } else {
//                return MatchStatus.STALEMATE;
//            }
//        }
//    }
//
//    /**
//     * The "Fail Fast" Engine.
//     * Iterates through all pieces. As soon as it finds ONE valid move, it returns true.
//     */
//    private boolean hasAtLeastOneLegalMove(Board board, Color color) {
//        for (int i = 0; i < 64; i++) {
//            Square src = Square.fromIndex(i);
//            Optional<Piece> pieceOpt = board.getPieceAt(src);
//
//            // Only look at pieces belonging to the active player
//            if (pieceOpt.isPresent() && pieceOpt.get().color() == color) {
//                Piece piece = pieceOpt.get();
//                List<Move> candidates = generateCandidateMoves(board, src, piece);
//
//                for (Move move : candidates) {
//                    try {
//                        // If this succeeds, the game is NOT over.
//                        validator.validate(board, move, color);
//                        return true;
//                    } catch (Exception ignored) {
//                        // Move was illegal (e.g. results in self-check), keep looking
//                    }
//                }
//            }
//        }
//        return false; // Exhausted all pieces and all moves.
//    }
//
//    /**
//     * Generates "Pseudo-Legal" moves based on geometry only.
//     * The validator will filter out the ones that result in self-check.
//     */
//    private List<Move> generateCandidateMoves(Board board, Square src, Piece piece) {
//        List<Move> moves = new ArrayList<>();
//
//        // We iterate over all squares to see where this piece *could* physically go.
//        // (In a high-performance engine, we'd use lookup tables/bitboards here).
//        for (int j = 0; j < 64; j++) {
//            if (src.index() == j) continue;
//
//            Square dst = Square.fromIndex(j);
//            Move move = new Move(src, dst);
//
//            // Optimization: Don't even try if the piece type can't reach that square
//            if (canPieceReach(piece.type(), src, dst, piece.color())) {
//                moves.add(move);
//            }
//        }
//        return moves;
//    }
//
////  --- Helpers ---
//
//    private boolean isInsufficientMaterial(Board board) {
//        int whitePower = 0;
//        int blackPower = 0;
//
//        for (int i = 0; i < 64; i++) {
//            Optional<Piece> p = board.getPieceAt(Square.fromIndex(i));
//            if (p.isPresent()) {
//                int value = getMaterialValue(p.get().type());
//                if (p.get().isWhite()) whitePower += value;
//                else blackPower += value;
//            }
//        }
//
//        // King (0) vs King (0)
//        if (whitePower == 0 && blackPower == 0) return true;
//
//        // King + Minor (3) vs King (0)
//        if ((whitePower <= 3 && blackPower == 0) || (blackPower <= 3 && whitePower == 0)) return true;
//
//        return false;
//    }
//
//    private int getMaterialValue(Piece.PieceType type) {
//        return switch (type) {
//            case KING -> 0; // Ignore King for material count
//            case PAWN -> 100; // Pawns means NOT insufficient
//            case KNIGHT, BISHOP -> 3;
//            case ROOK -> 50;
//            case QUEEN -> 90;
//        };
//    }
//
//    // Simple geometry check to reduce candidates
//    private boolean canPieceReach(Piece.PieceType type, Square src, Square dst, Color color) {
//        int dCol = Math.abs((src.index() / 8) - (dst.index() / 8));
//        int dRow = Math.abs((src.index() % 8) - (dst.index() % 8));
//
//        return switch (type) {
//            case PAWN -> {
//                int direction = (color == Color.WHITE) ? 1 : -1;
//                int rankDiff = (dst.index() % 8) - (src.index() % 8);
//                yield (dCol == 0 || dCol == 1) && (rankDiff == direction || rankDiff == 2 * direction);
//            }
//            case KNIGHT -> (dCol == 1 && dRow == 2) || (dCol == 2 && dRow == 1);
//            case BISHOP -> dCol == dRow;
//            case ROOK -> dCol == 0 || dRow == 0;
//            case QUEEN -> dCol == dRow || dCol == 0 || dRow == 0;
//            case KING -> dCol <= 1 && dRow <= 1; // Ignore castling for candidates to keep it simple
//        };
//    }
//
//}
