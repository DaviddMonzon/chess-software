package software.ulpgc.chess.authenticationservice.architecture.usecases;

public class InvalidSessionException extends RuntimeException {
    public InvalidSessionException() {
        super("Invalid or expired session");
    }
}
