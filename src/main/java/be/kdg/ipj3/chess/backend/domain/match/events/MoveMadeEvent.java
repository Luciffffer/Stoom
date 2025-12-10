package be.kdg.ipj3.chess.backend.domain.match.events;

import be.kdg.ipj3.chess.backend.domain.DomainEvent;
import be.kdg.ipj3.chess.backend.domain.match.MatchId;
import be.kdg.ipj3.chess.backend.domain.match.board.Color;
import be.kdg.ipj3.chess.backend.domain.match.board.Move;

public final class MoveMadeEvent extends DomainEvent {
    private final MatchId matchId;
    private final Move move;
    private final Color playerColor;

    public MoveMadeEvent(
            final MatchId matchId,
            final Move move,
            final Color playerColor
    ) {
        super();
        this.matchId = matchId;
        this.move = move;
        this.playerColor = playerColor;
    }

    // Getters

    public MatchId getMatchId() {
        return matchId;
    }

    public Move getMove() {
        return move;
    }

    public Color getPlayerColor() {
        return playerColor;
    }
}
