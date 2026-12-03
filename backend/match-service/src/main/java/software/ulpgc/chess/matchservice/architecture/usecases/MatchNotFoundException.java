package software.ulpgc.chess.matchservice.architecture.usecases;

public class MatchNotFoundException extends RuntimeException {
    public MatchNotFoundException(String id) {
        super("Match not found: " + id);
    }
}
