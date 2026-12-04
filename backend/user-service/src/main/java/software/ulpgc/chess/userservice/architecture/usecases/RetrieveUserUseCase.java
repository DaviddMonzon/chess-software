package software.ulpgc.chess.userservice.architecture.usecases;

import software.ulpgc.chess.userservice.architecture.model.User;
import software.ulpgc.chess.userservice.architecture.ports.UserStore;

public class RetrieveUserUseCase {
    private final UserStore store;

    public RetrieveUserUseCase(UserStore store) {
        this.store = store;
    }

    public User execute(String nickname) {
        return store.load(nickname).orElseThrow(() -> new UserNotFoundException(nickname));
    }
}
