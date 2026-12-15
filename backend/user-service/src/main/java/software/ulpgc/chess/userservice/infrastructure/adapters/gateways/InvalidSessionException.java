package software.ulpgc.chess.userservice.infrastructure.adapters.gateways;

public class InvalidSessionException extends RuntimeException {
    public InvalidSessionException() {
        super("Invalid or expired session");
    }
}
