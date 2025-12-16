package be.kdg.ipj3.chess.backend.infrastructure.client.dto;

import be.kdg.ipj3.chess.backend.domain.match.board.Board;
import com.fasterxml.jackson.annotation.JsonProperty;

public record StateFlags(
        @JsonProperty("castling_rights")
        StateFlags.CastlingRights castlingRights,
        @JsonProperty("en_passant_target")
        String enPassantTarget,
        @JsonProperty("half_move_clock")
        int halfMoveClock,
        @JsonProperty("full_move_number")
        int fullMoveNumber
) {
    public static StateFlags fromDomain(Board board) {
        return new StateFlags(
                new CastlingRights(
                        board.getCastlingRights().canWhiteCastleKingSide(),
                        board.getCastlingRights().canWhiteCastleQueenSide(),
                        board.getCastlingRights().canBlackCastleKingSide(),
                        board.getCastlingRights().canBlackCastleQueenSide()
                ),
                board.getEnPassantTarget() != null ? board.getEnPassantTarget().toString().toLowerCase() : null,
                board.getHalfMoveClock(),
                board.getFullMoveNumber()
        );
    }

    public record CastlingRights(
            @JsonProperty("white_king_side")
            boolean whiteKingSide,
            @JsonProperty("white_queen_side")
            boolean whiteQueenSide,
            @JsonProperty("black_king_side")
            boolean blackKingSide,
            @JsonProperty("black_queen_side")
            boolean blackQueenSide
    ) { }
}
