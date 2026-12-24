package software.ulpgc.chess.webapp.architecture.ports;

public class UnreachableBackendException extends RuntimeException {
    public UnreachableBackendException(String message, Throwable cause) {
        super(message, cause);
    }
}
