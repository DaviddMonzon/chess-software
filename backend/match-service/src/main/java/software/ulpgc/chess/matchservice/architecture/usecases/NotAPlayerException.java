package software.ulpgc.chess.matchservice.architecture.usecases;

public class NotAPlayerException extends RuntimeException {
    public NotAPlayerException(String player) {
        super("Not a player of this match");
    }
}
