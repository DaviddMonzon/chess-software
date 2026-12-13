package software.ulpgc.chess.matchservice.architecture.usecases;

public class NotYourTurnException extends RuntimeException {
    public NotYourTurnException(String player) {
        super("Not your turn");
    }
}
