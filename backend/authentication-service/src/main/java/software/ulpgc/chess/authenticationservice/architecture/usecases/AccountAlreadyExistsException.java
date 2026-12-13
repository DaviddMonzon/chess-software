package software.ulpgc.chess.authenticationservice.architecture.usecases;

public class AccountAlreadyExistsException extends RuntimeException {
    public AccountAlreadyExistsException(String nickname) {
        super("Nickname already in use: " + nickname);
    }
}
