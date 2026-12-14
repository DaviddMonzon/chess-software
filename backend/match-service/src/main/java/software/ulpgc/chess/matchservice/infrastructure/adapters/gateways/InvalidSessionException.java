package software.ulpgc.chess.matchservice.infrastructure.adapters.gateways;

public class InvalidSessionException extends RuntimeException {
    public InvalidSessionException() {
        super("Invalid or expired session");
    }
}
