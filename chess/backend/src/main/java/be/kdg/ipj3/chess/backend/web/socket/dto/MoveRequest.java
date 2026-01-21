package be.kdg.ipj3.chess.backend.web.socket.dto;

public record MoveRequest(
        String from,
        String to,
        String promotion
) {
}
