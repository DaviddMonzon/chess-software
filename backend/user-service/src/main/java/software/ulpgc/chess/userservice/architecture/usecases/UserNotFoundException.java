package software.ulpgc.chess.userservice.architecture.usecases;

public class UserNotFoundException extends RuntimeException {
    public UserNotFoundException(String nickname) {
        super("User not found: " + nickname);
    }
}
