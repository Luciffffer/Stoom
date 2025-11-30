package be.kdg.ipj3.tictactoe.backend.application.dtos;

import be.kdg.ipj3.tictactoe.backend.domain.UserId;
import be.kdg.ipj3.tictactoe.backend.domain.match.Match;
import be.kdg.ipj3.tictactoe.backend.domain.match.MatchType;
import be.kdg.ipj3.tictactoe.backend.domain.match.Symbol;
import be.kdg.ipj3.tictactoe.backend.web.api.match.dtos.BoardDto;

import java.time.LocalDateTime;
import java.util.UUID;

public record MatchDto(




        UUID id,
        BoardDto board,
        MatchType matchType,
        Symbol aiSymbol,
        UUID currentPlayerUserId,
        LocalDateTime turnStartedAt,
        LocalDateTime turnEndsAt,
        UUID winner,
        boolean isOver,
        boolean isDraw,
        UUID opponentUserId,
        String opponentUsername,
        Symbol opponentSymbol
) {

    public static MatchDto from(final Match match, UserId currentPlayer, UserId winnerUserId, UserId opponentUserId, String opponentUsername, Symbol opponentSymbol) {
        return new MatchDto(
                match.getId().id(),
                BoardDto.from(match.getBoard()),
                match.getMatchType(),
                match.getAiSymbol(),
                currentPlayer != null ? currentPlayer.id() : null,
                match.getTurnStartedAt(),
                match.getTurnEndsAt(),
                winnerUserId != null ? winnerUserId.id() : null,
                match.getIsOver(),
                match.getIsDraw() && winnerUserId == null,
                opponentUserId != null ? opponentUserId.id() : null,
                opponentUsername,
                opponentSymbol
        );
    }
}
