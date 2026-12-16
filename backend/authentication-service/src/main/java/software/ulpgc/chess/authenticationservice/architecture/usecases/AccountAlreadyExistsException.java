package software.ulpgc.chess.authenticationservice.architecture.usecases;

public class AccountAlreadyExistsException extends RuntimeException {
    public AccountAlreadyExistsException(String nickname) {
        super("Account already exists: " + nickname);
    }
}
