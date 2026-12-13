package software.ulpgc.chess.authenticationservice.architecture.ports;

import software.ulpgc.chess.authenticationservice.architecture.model.Account;

import java.util.Optional;

public interface AccountStore {
    Optional<Account> loadByNickname(String nickname);

    Optional<Account> loadByEmail(String email);

    void save(Account account);

    void update(Account account);
}
