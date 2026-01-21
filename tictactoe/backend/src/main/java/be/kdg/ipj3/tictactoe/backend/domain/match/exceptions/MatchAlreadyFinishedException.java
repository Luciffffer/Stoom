package be.kdg.ipj3.tictactoe.backend.domain.match.exceptions;

public class MatchAlreadyFinishedException extends RuntimeException {
    public MatchAlreadyFinishedException(String msg) { super(msg); }
}