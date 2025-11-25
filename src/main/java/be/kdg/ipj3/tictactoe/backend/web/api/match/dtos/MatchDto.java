package be.kdg.ipj3.tictactoe.backend.web.api.match.dtos;

import be.kdg.ipj3.tictactoe.backend.domain.match.Match;
import be.kdg.ipj3.tictactoe.backend.domain.match.MatchType;
import be.kdg.ipj3.tictactoe.backend.domain.match.Symbol;

import java.time.LocalDateTime;
import java.util.UUID;

public record MatchDto(
        UUID id,
        BoardDto board,
        MatchType matchType,
        Symbol aiSymbol,
        UUID currentPlayer,
        LocalDateTime turnStartedAt,
        LocalDateTime turnEndsAt
) {

    public static MatchDto from(final Match match) {
        return new MatchDto(
                match.getId().id(),
                BoardDto.from(match.getBoard()),
                match.getMatchType(),
                match.getAiSymbol(),
                match.getCurrentPlayer() != null ? match.getCurrentPlayer().id() : null,
                match.getTurnStartedAt(),
                match.getTurnEndsAt()
        );
    }
}
