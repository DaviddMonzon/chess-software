package software.ulpgc.chess.matchservice.architecture.usecases;

public class InvalidSessionException extends RuntimeException {
    public InvalidSessionException() {
        super("Invalid or expired session");
    }
}
