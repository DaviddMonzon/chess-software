package software.ulpgc.chess.userservice.architecture.usecases;

import software.ulpgc.chess.userservice.architecture.model.User;
import software.ulpgc.chess.userservice.architecture.ports.UserStore;

public class RegisterUserUseCase {
    private final UserStore store;

    public RegisterUserUseCase(UserStore store) {
        this.store = store;
    }

    public void execute(User user) {
        synchronized (store) {
            if (store.load(user.nickname()).isPresent()) throw new UserAlreadyExistsException(user.nickname());
            store.save(user);
        }
    }
}
