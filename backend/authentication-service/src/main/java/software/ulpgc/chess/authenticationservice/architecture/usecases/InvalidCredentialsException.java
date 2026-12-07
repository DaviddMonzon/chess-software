package software.ulpgc.chess.authenticationservice.architecture.usecases;

public class InvalidCredentialsException extends RuntimeException {
    public InvalidCredentialsException() {
        super("Invalid credentials");
    }
}
