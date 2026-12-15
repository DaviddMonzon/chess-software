package software.ulpgc.chess.playerservice.infrastructure.adapters.endpoints;

public class InvalidServiceKeyException extends RuntimeException {
    public InvalidServiceKeyException() {
        super("Invalid service key");
    }
}
