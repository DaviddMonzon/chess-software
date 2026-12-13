package software.ulpgc.chess.authenticationservice.architecture.usecases;

import software.ulpgc.chess.authenticationservice.architecture.model.Account;
import software.ulpgc.chess.authenticationservice.architecture.model.Password;
import software.ulpgc.chess.authenticationservice.architecture.ports.AccountStore;
import software.ulpgc.chess.authenticationservice.architecture.ports.PasswordHasher;
import software.ulpgc.chess.authenticationservice.architecture.ports.SessionStore;

public class ChangePasswordUseCase {
    private final AccountStore accounts;
    private final SessionStore sessions;
    private final PasswordHasher hasher;
    private final PasswordConfirmation confirmation;

    public ChangePasswordUseCase(AccountStore accounts, SessionStore sessions, PasswordHasher hasher) {
        this.accounts = accounts;
        this.sessions = sessions;
        this.hasher = hasher;
        this.confirmation = new PasswordConfirmation(accounts, sessions, hasher);
    }

    public void execute(String token, String currentPassword, Password newPassword) {
        synchronized (accounts) {
            Account account = confirmation.accountOf(token, currentPassword);
            if (newPassword.value().equalsIgnoreCase(account.nickname())) throw new IllegalArgumentException("Password must not be the nickname");
            accounts.update(account.withPasswordHash(hasher.hash(newPassword)));
            sessions.deleteByNickname(account.nickname());
        }
    }
}
