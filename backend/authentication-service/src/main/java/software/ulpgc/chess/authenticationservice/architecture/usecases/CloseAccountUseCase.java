package software.ulpgc.chess.authenticationservice.architecture.usecases;

import software.ulpgc.chess.authenticationservice.architecture.model.Account;
import software.ulpgc.chess.authenticationservice.architecture.ports.AccountStore;
import software.ulpgc.chess.authenticationservice.architecture.ports.PasswordHasher;
import software.ulpgc.chess.authenticationservice.architecture.ports.SessionStore;

public class CloseAccountUseCase {
    private final AccountStore accounts;
    private final SessionStore sessions;
    private final PasswordConfirmation confirmation;

    public CloseAccountUseCase(AccountStore accounts, SessionStore sessions, PasswordHasher hasher) {
        this.accounts = accounts;
        this.sessions = sessions;
        this.confirmation = new PasswordConfirmation(accounts, sessions, hasher);
    }

    public void execute(String token, String password) {
        synchronized (accounts) {
            Account account = confirmation.accountOf(token, password);
            accounts.update(account.close());
            sessions.deleteByNickname(account.nickname());
        }
    }
}
