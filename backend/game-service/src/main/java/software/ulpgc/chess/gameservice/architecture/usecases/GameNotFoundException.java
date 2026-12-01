package software.ulpgc.chess.gameservice.architecture.usecases;

public class GameNotFoundException extends RuntimeException {
    public GameNotFoundException(String id) {
        super("Game not found: " + id);
    }
}
