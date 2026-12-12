package software.ulpgc.chess.playerservice.architecture.usecases;

public class PlayerAlreadyExistsException extends RuntimeException {
    public PlayerAlreadyExistsException(String nickname) {
        super("Player already exists: " + nickname);
    }
}
