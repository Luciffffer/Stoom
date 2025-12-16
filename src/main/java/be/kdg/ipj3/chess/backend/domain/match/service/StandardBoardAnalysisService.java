//package be.kdg.ipj3.chess.backend.domain.match.service;
//
//import be.kdg.ipj3.chess.backend.domain.exception.IllegalMoveException;
//import be.kdg.ipj3.chess.backend.domain.match.board.*;
//import org.springframework.stereotype.Service;
//
//import java.util.Optional;
//
//@Service
//public class StandardBoardAnalysisService implements BoardAnalysisService {
//
//    @Override
//    public boolean isKingInCheck(Board board, Color kingColor) {
//        Square kingPos = findKing(board, kingColor);
//        return isSquareAttacked(board, kingPos, kingColor.opposite());
//    }
//
//    @Override
//    public Square findKing(Board board, Color color) {
//        for (int i = 0; i < 64; i++) {
//            Square s = Square.fromIndex(i);
//            Optional<Piece> p = board.getPieceAt(s);
//            if (p.isPresent() && p.get().type() == Piece.PieceType.KING && p.get().color() == color) {
//                return s;
//            }
//        }
//        throw new IllegalStateException("Board is missing a " + color + " King!");
//    }
//
//    @Override
//    public boolean isSquareAttacked(Board board, Square target, Color attackerColor) {
//        for (int i = 0; i < 64; i++) {
//            Square s = Square.fromIndex(i);
//            Optional<Piece> p = board.getPieceAt(s);
//
//            if (p.isPresent() && p.get().color() == attackerColor) {
//                if (canPieceAttackSquare(board, s, target, p.get())) {
//                    return true;
//                }
//            }
//        }
//        return false;
//    }
//
//    @Override
//    public boolean canPieceAttackSquare(Board board, Square from, Square target, Piece piece) {
//        Move attackMove = new Move(from, target);
//
//        try {
//            switch (piece.type()) {
//                case PAWN -> {
//                    validatePawn(board, attackMove, piece);
//                }
//                case KNIGHT -> validateKnight(attackMove);
//                case BISHOP -> validateBishop(board, attackMove);
//                case ROOK -> validateRook(board, attackMove);
//                case QUEEN -> validateQueen(board, attackMove);
//                case KING -> {
//                    int dCol = Math.abs((from.index() / 8) - (target.index() / 8));
//                    int dRow = Math.abs((from.index() % 8) - (target.index() % 8));
//                    if (dCol <= 1 && dRow <= 1) {
//                        return true;
//                    } else {
//                        throw new IllegalMoveException("Invalid King pattern.");
//                    }
//                }
//            }
//            return true;
//        } catch (IllegalMoveException e) {
//            return false;
//        }
//    }
//
//}
