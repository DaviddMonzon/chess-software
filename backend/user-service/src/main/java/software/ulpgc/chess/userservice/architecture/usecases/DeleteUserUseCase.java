package software.ulpgc.chess.userservice.architecture.usecases;

import software.ulpgc.chess.userservice.architecture.ports.UserStore;

public class DeleteUserUseCase {
    private final UserStore store;

    public DeleteUserUseCase(UserStore store) {
        this.store = store;
    }

    public void execute(String nickname) {
        synchronized (store) {
            store.delete(store.load(nickname).orElseThrow(() -> new UserNotFoundException(nickname)).nickname());
        }
    }
}
