package software.ulpgc.chess.authenticationservice.infrastructure.adapters.persistence;

import software.ulpgc.chess.authenticationservice.architecture.model.Account;
import software.ulpgc.chess.authenticationservice.architecture.ports.AccountStore;

import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

public class InMemoryAccountStore implements AccountStore {
    private final Map<String, Account> accounts = new ConcurrentHashMap<>();

    @Override
    public Optional<Account> loadByNickname(String nickname) {
        return Optional.ofNullable(accounts.get(keyOf(nickname)));
    }

    @Override
    public Optional<Account> loadByEmail(String email) {
        return accounts.values().stream()
                .filter(account -> account.email().equalsIgnoreCase(email))
                .findFirst();
    }

    @Override
    public void save(Account account) {
        accounts.put(keyOf(account.nickname()), account);
    }

    @Override
    public void update(Account account) {
        save(account);
    }

    private static String keyOf(String nickname) {
        return nickname.toLowerCase(Locale.ROOT);
    }
}
