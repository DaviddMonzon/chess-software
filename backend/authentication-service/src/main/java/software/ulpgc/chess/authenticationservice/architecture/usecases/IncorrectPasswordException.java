package software.ulpgc.chess.authenticationservice.architecture.usecases;

public class IncorrectPasswordException extends RuntimeException {
    public IncorrectPasswordException() {
        super("Incorrect password");
    }
}
