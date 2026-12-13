package software.ulpgc.chess.matchservice.architecture.usecases;

public class GameOverException extends RuntimeException {
    public GameOverException() {
        super("Game is over");
    }
}
