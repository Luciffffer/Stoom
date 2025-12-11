package be.kdg.ipj3.chess.backend.api.socket.dto;

public record MoveRequest(
        String from,
        String to,
        String promotion
) {
}
