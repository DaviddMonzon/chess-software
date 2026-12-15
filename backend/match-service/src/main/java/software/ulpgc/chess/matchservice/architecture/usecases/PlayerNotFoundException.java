package software.ulpgc.chess.matchservice.architecture.usecases;

public class PlayerNotFoundException extends RuntimeException {
    public PlayerNotFoundException(String nickname) {
        super("Player not found: " + nickname);
    }
}
