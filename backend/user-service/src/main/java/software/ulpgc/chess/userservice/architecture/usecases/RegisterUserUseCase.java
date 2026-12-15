package software.ulpgc.chess.userservice.architecture.usecases;

import software.ulpgc.chess.userservice.architecture.model.User;
import software.ulpgc.chess.userservice.architecture.ports.PlayerGateway;
import software.ulpgc.chess.userservice.architecture.ports.UserStore;

public class RegisterUserUseCase {
    private final UserStore store;
    private final PlayerGateway players;

    public RegisterUserUseCase(UserStore store, PlayerGateway players) {
        this.store = store;
        this.players = players;
    }

    public void execute(User user, String skillLevel) {
        synchronized (store) {
            if (store.load(user.nickname()).isPresent()) throw new UserAlreadyExistsException(user.nickname());
            players.create(user.nickname(), skillLevel);
            store.save(user);
        }
    }
}
