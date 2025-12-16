package be.kdg.ipj3.chess.backend.domain.match;

public enum TerminationReason {
    // Decisive
    CHECKMATE,
    RESIGNATION,
    TIMEOUT,
    ABANDONMENT,

    // Draws
    STALEMATE,
    INSUFFICIENT_MATERIAL,
    THREEFOLD_REPETITION,
    FIFTY_MOVE_RULE,
    MUTUAL_AGREEMENT,

    // Administrative
    SERVER_ERROR
}
