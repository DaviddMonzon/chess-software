package software.ulpgc.chess.matchservice.architecture.usecases;

public class GameOverException extends RuntimeException {
    public GameOverException(String id) {
        super("Game is over");
    }
}
