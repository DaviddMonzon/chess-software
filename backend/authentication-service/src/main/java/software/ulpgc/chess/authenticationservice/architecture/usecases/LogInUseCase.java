package software.ulpgc.chess.authenticationservice.architecture.usecases;

import software.ulpgc.chess.authenticationservice.architecture.model.Account;
import software.ulpgc.chess.authenticationservice.architecture.model.Session;
import software.ulpgc.chess.authenticationservice.architecture.ports.AccountStore;
import software.ulpgc.chess.authenticationservice.architecture.ports.PasswordHasher;
import software.ulpgc.chess.authenticationservice.architecture.ports.SessionStore;

import java.security.SecureRandom;
import java.time.Duration;
import java.time.Instant;
import java.util.Base64;
import java.util.Optional;

public class LogInUseCase {
    private static final Duration SESSION_DURATION = Duration.ofHours(24);
    private static final int TOKEN_BYTES = 32;
    private static final SecureRandom RANDOM = new SecureRandom();
    private static final String UNKNOWN_ACCOUNT_HASH = "";
    private final AccountStore accounts;
    private final SessionStore sessions;
    private final PasswordHasher hasher;

    public LogInUseCase(AccountStore accounts, SessionStore sessions, PasswordHasher hasher) {
        this.accounts = accounts;
        this.sessions = sessions;
        this.hasher = hasher;
    }

    public Session execute(String login, String password) {
        Optional<Account> account = accountOf(login);
        if (!hasher.matches(password, account.map(Account::passwordHash).orElse(UNKNOWN_ACCOUNT_HASH)) || isClosed(account)) throw new InvalidCredentialsException();
        Session session = new Session(newToken(), account.orElseThrow().nickname(), Instant.now().plus(SESSION_DURATION));
        sessions.save(session);
        return session;
    }

    private static boolean isClosed(Optional<Account> account) {
        return account.filter(Account::closed).isPresent();
    }

    private Optional<Account> accountOf(String login) {
        return login.contains("@") ? accounts.loadByEmail(login) : accounts.loadByNickname(login);
    }

    private static String newToken() {
        byte[] bytes = new byte[TOKEN_BYTES];
        RANDOM.nextBytes(bytes);
        return Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
    }
}
