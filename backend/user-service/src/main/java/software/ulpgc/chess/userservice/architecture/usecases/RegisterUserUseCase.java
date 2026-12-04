package software.ulpgc.chess.userservice.architecture.usecases;

import software.ulpgc.chess.userservice.architecture.model.User;
import software.ulpgc.chess.userservice.architecture.ports.UserStore;

public class RegisterUserUseCase {
    private final UserStore store;

    public RegisterUserUseCase(UserStore store) {
        this.store = store;
    }

    public synchronized void execute(User user) {
        if (store.load(user.nickname()).isPresent()) throw new IllegalStateException("Nickname already taken: " + user.nickname());
        store.save(user);
    }
}
