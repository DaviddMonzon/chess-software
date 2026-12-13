package software.ulpgc.chess.matchservice.architecture.usecases;

public class MatchFullException extends RuntimeException {
    public MatchFullException() {
        super("Match already has an opponent");
    }
}
