package software.ulpgc.chess.userservice.architecture.usecases;

import software.ulpgc.chess.userservice.architecture.model.User;
import software.ulpgc.chess.userservice.architecture.ports.UserStore;

public class UpdateUserUseCase {
    private final UserStore store;

    public UpdateUserUseCase(UserStore store) {
        this.store = store;
    }

    public User execute(User user) {
        synchronized (store) {
            User updated = withStoredNickname(user, store.load(user.nickname()).orElseThrow(() -> new UserNotFoundException(user.nickname())));
            store.save(updated);
            return updated;
        }
    }

    private static User withStoredNickname(User user, User stored) {
        return new User(stored.nickname(), user.name(), user.birthDate(), user.gender(), user.photoUrl());
    }
}
