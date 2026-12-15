package software.ulpgc.chess.userservice.infrastructure.adapters.persistence;

import software.ulpgc.chess.userservice.architecture.model.User;
import software.ulpgc.chess.userservice.architecture.ports.UserStore;

import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

public class InMemoryUserStore implements UserStore {
    private final Map<String, User> users = new ConcurrentHashMap<>();

    @Override
    public Optional<User> load(String nickname) {
        return Optional.ofNullable(users.get(keyOf(nickname)));
    }

    @Override
    public void save(User user) {
        users.put(keyOf(user.nickname()), user);
    }

    @Override
    public void delete(String nickname) {
        users.remove(keyOf(nickname));
    }

    private static String keyOf(String nickname) {
        return nickname.toLowerCase(Locale.ROOT);
    }
}
