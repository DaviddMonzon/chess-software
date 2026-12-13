package software.ulpgc.chess.userservice.architecture.usecases;

public class UserAlreadyExistsException extends RuntimeException {
    public UserAlreadyExistsException(String nickname) {
        super("Nickname already taken: " + nickname);
    }
}
