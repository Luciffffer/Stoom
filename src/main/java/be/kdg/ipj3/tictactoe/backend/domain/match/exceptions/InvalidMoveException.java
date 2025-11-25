package be.kdg.ipj3.tictactoe.backend.domain.match.exceptions;

public class InvalidMoveException extends RuntimeException {
    public InvalidMoveException(String msg) { super(msg); }
}