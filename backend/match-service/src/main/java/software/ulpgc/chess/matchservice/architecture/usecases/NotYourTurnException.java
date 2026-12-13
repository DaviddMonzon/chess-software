package software.ulpgc.chess.matchservice.architecture.usecases;

public class NotYourTurnException extends RuntimeException {
    public NotYourTurnException() {
        super("Not your turn");
    }
}
