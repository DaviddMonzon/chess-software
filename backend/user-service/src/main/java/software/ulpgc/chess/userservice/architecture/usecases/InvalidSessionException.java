package software.ulpgc.chess.userservice.architecture.usecases;

public class InvalidSessionException extends RuntimeException {
    public InvalidSessionException() {
        super("Invalid or expired session");
    }
}
