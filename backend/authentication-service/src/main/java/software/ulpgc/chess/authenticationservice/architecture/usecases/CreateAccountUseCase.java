package software.ulpgc.chess.authenticationservice.architecture.usecases;

import software.ulpgc.chess.authenticationservice.architecture.model.Account;
import software.ulpgc.chess.authenticationservice.architecture.model.Password;
import software.ulpgc.chess.authenticationservice.architecture.ports.AccountStore;
import software.ulpgc.chess.authenticationservice.architecture.ports.PasswordHasher;

public class CreateAccountUseCase {
    private final AccountStore accounts;
    private final PasswordHasher hasher;

    public CreateAccountUseCase(AccountStore accounts, PasswordHasher hasher) {
        this.accounts = accounts;
        this.hasher = hasher;
    }

    public void execute(String nickname, String email, Password password) {
        synchronized (accounts) {
            if (password.value().equalsIgnoreCase(nickname)) throw new IllegalArgumentException("Password must not be the nickname");
            if (accounts.loadByNickname(nickname).isPresent()) throw new AccountAlreadyExistsException(nickname);
            if (accounts.loadByEmail(email).isPresent()) throw new EmailAlreadyInUseException(email);
            accounts.save(Account.of(nickname, email, hasher.hash(password)));
        }
    }
}
