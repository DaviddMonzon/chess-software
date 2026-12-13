package software.ulpgc.chess.matchservice.architecture.usecases;

public class AwaitingOpponentException extends RuntimeException {
    public AwaitingOpponentException(String id) {
        super("Match is awaiting opponent");
    }
}
