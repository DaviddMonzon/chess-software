package software.ulpgc.chess.webapp.architecture.ports;

public class BackendException extends RuntimeException {
    public BackendException(String message, Throwable cause) {
        super(message, cause);
    }
}
