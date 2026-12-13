package software.ulpgc.chess.matchservice.architecture.usecases;

public class NotAPlayerException extends RuntimeException {
    public NotAPlayerException() {
        super("Not a player of this match");
    }
}
