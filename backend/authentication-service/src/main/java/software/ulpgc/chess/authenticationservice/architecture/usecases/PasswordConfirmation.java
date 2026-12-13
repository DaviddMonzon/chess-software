package software.ulpgc.chess.authenticationservice.architecture.usecases;

import software.ulpgc.chess.authenticationservice.architecture.model.Account;
import software.ulpgc.chess.authenticationservice.architecture.ports.AccountStore;
import software.ulpgc.chess.authenticationservice.architecture.ports.PasswordHasher;
import software.ulpgc.chess.authenticationservice.architecture.ports.SessionStore;

public class PasswordConfirmation {
    private final AccountStore accounts;
    private final SessionStore sessions;
    private final PasswordHasher hasher;

    public PasswordConfirmation(AccountStore accounts, SessionStore sessions, PasswordHasher hasher) {
        this.accounts = accounts;
        this.sessions = sessions;
        this.hasher = hasher;
    }

    public Account accountOf(String token, String password) {
        Account account = accounts.loadByNickname(nicknameOf(token)).orElseThrow(InvalidSessionException::new);
        if (!hasher.matches(password, account.passwordHash())) throw new IncorrectPasswordException();
        return account;
    }

    private String nicknameOf(String token) {
        return sessions.load(token).filter(session -> !session.isExpired()).orElseThrow(InvalidSessionException::new).nickname();
    }
}
