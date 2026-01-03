package be.kdg.ipj3.chess.backend.application.match.query;

import be.kdg.ipj3.chess.backend.domain.match.MatchId;
import be.kdg.ipj3.chess.backend.domain.match.MatchResult;
import be.kdg.ipj3.chess.backend.domain.match.MatchStatus;
import be.kdg.ipj3.chess.backend.domain.match.MoveRecord;
import be.kdg.ipj3.chess.backend.domain.match.board.Move;

import java.net.URI;
import java.time.Instant;

public record MatchStateDto(
    MatchId matchId,
    String fen,
    MatchStatus status,
    MatchResult matchResult,
    PlayerDto whitePlayer,
    PlayerDto blackPlayer,
    MoveRecord lastMove,
    Instant deadlineForNextMove,
    int moveNumber
) {
    public record PlayerDto(
            String id,
            String displayName,
            URI profilePictureUrl,
            boolean isAi,
            long timeLeftSeconds
    ) { }

//    public record MoveDto(
//            String from,
//            String to,
//            String promotionPieceType
//    ) {
//        public static MoveDto fromDomain(Move move) {
//            return new MoveDto(
//                    move.from().toString(),
//                    move.to().toString(),
//                    move.promotionType() != null ? move.promotionType().name() : null
//            );
//        }
//    }
}
