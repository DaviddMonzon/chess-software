package software.ulpgc.chess.matchservice.architecture.usecases;

public class OwnMatchException extends RuntimeException {
    public OwnMatchException() {
        super("Cannot join your own match");
    }
}
