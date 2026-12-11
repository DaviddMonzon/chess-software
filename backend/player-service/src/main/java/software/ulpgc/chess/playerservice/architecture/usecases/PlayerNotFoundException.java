package software.ulpgc.chess.playerservice.architecture.usecases;

public class PlayerNotFoundException extends RuntimeException {
    public PlayerNotFoundException(String nickname) {
        super("Player not found: " + nickname);
    }
}
