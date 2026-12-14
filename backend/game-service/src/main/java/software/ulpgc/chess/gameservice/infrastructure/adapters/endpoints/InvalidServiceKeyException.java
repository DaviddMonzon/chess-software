package software.ulpgc.chess.gameservice.infrastructure.adapters.endpoints;

public class InvalidServiceKeyException extends RuntimeException {
    public InvalidServiceKeyException() {
        super("Invalid service key");
    }
}
