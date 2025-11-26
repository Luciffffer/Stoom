package be.kdg.ipj3.tictactoe.backend.web.api.session.dtos;

import be.kdg.ipj3.tictactoe.backend.domain.match.Board;
import be.kdg.ipj3.tictactoe.backend.domain.match.Symbol;
import be.kdg.ipj3.tictactoe.backend.domain.session.Session;

import java.util.UUID;


public record SessionDto(
        UUID id,
        UUID userId,
        String username,
        Symbol symbol
        ) {

    public static SessionDto from(final Session session) {
        return new SessionDto(
                session.getId().id(),
                session.getUserId().id(),
                session.getUsername(),
                session.getSymbol()
        );
    }
}