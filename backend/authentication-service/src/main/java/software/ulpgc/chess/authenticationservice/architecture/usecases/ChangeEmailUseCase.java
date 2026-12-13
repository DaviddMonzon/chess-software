package software.ulpgc.chess.authenticationservice.architecture.usecases;

import software.ulpgc.chess.authenticationservice.architecture.model.Account;
import software.ulpgc.chess.authenticationservice.architecture.ports.AccountStore;
import software.ulpgc.chess.authenticationservice.architecture.ports.PasswordHasher;
import software.ulpgc.chess.authenticationservice.architecture.ports.SessionStore;

public class ChangeEmailUseCase {
    private final AccountStore accounts;
    private final PasswordConfirmation confirmation;

    public ChangeEmailUseCase(AccountStore accounts, SessionStore sessions, PasswordHasher hasher) {
        this.accounts = accounts;
        this.confirmation = new PasswordConfirmation(accounts, sessions, hasher);
    }

    public Account execute(String token, String password, String email) {
        synchronized (accounts) {
            Account updated = confirmation.accountOf(token, password).withEmail(email);
            if (isUsedByAnotherAccount(updated)) throw new EmailAlreadyInUseException(email);
            accounts.update(updated);
            return updated;
        }
    }

    private boolean isUsedByAnotherAccount(Account account) {
        return accounts.loadByEmail(account.email()).filter(other -> !other.nickname().equalsIgnoreCase(account.nickname())).isPresent();
    }
}
