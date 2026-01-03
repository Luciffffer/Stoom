package be.kdg.ipj3.chess.backend.web.socket.dto;

import be.kdg.ipj3.chess.backend.domain.match.MoveRecord;
import be.kdg.ipj3.chess.backend.domain.match.board.Color;

public record MoveRecordDto(
        String from,
        String to,
        String pieceMoved,
        String promotionPieceType,
        Color colorMoved,
        String previousFen,
        String capturedPieceType,
        boolean isEnPassant,
        boolean isCastling,
        int moveNumber,
        String fenSnapshot,
        boolean isCheck,
        boolean isCheckmate
) {
    public static MoveRecordDto fromDomain(MoveRecord moveRecord) {
        return new MoveRecordDto(
                moveRecord.getFrom().toString(),
                moveRecord.getTo().toString(),
                moveRecord.getPieceMoved().name(),
                moveRecord.getPromotionPiece() != null ? moveRecord.getPromotionPiece().name() : null,
                moveRecord.getColorMoved(),
                moveRecord.getPreviousFen(),
                moveRecord.getCapturedPiece() != null ? moveRecord.getCapturedPiece().name() : null,
                moveRecord.isEnPassant(),
                moveRecord.isCastling(),
                moveRecord.getMoveNumber(),
                moveRecord.getFenSnapshot(),
                moveRecord.isCheck(),
                moveRecord.isCheckmate()
        );
    }
}
