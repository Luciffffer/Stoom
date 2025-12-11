package be.kdg.ipj3.chess.backend.infrastructure.config.websocket;

import be.kdg.ipj3.chess.backend.domain.match.MatchId;
import be.kdg.ipj3.chess.backend.domain.user.UserId;

import java.security.Principal;

public record MatchPrincipal(
        UserId userId,
        MatchId matchId
) implements Principal {

    @Override
    public String getName() {
        return userId.value().toString();
    }

}
