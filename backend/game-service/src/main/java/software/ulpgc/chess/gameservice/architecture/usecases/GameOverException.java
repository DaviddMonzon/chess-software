package software.ulpgc.chess.gameservice.architecture.usecases;

public class GameOverException extends RuntimeException {
    public GameOverException(String id) {
        super("Game is over: " + id);
    }
}
