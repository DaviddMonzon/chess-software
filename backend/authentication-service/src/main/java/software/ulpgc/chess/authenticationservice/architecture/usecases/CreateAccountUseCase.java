package software.ulpgc.chess.authenticationservice.architecture.usecases;

import software.ulpgc.chess.authenticationservice.architecture.model.Account;
import software.ulpgc.chess.authenticationservice.architecture.model.Password;
import software.ulpgc.chess.authenticationservice.architecture.ports.AccountStore;
import software.ulpgc.chess.authenticationservice.architecture.ports.PasswordHasher;
import software.ulpgc.chess.authenticationservice.architecture.ports.UserGateway;

public class CreateAccountUseCase {
    private final AccountStore accounts;
    private final UserGateway users;
    private final PasswordHasher hasher;

    public CreateAccountUseCase(AccountStore accounts, UserGateway users, PasswordHasher hasher) {
        this.accounts = accounts;
        this.users = users;
        this.hasher = hasher;
    }

    public synchronized void execute(String nickname, String email, Password password) {
        String registeredNickname = users.registeredNickname(nickname).orElseThrow(() -> new IllegalArgumentException("User not found: " + nickname));
        if (password.value().equalsIgnoreCase(nickname)) throw new IllegalArgumentException("Password must not be the nickname");
        if (accounts.loadByNickname(nickname).isPresent()) throw new IllegalStateException("Nickname already has an account: " + nickname);
        if (accounts.loadByEmail(email).isPresent()) throw new IllegalStateException("Email already in use: " + email);
        accounts.save(new Account(registeredNickname, email, hasher.hash(password)));
    }
}
