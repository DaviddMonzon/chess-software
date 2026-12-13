package software.ulpgc.chess.matchservice.architecture.usecases;

public class MatchFullException extends RuntimeException {
    public MatchFullException(String id) {
        super("Match already has an opponent");
    }
}
