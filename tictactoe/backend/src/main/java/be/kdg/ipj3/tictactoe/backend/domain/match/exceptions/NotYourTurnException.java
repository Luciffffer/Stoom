package be.kdg.ipj3.tictactoe.backend.domain.match.exceptions;

public class NotYourTurnException extends RuntimeException {
    public NotYourTurnException(String msg) { super(msg); }
}