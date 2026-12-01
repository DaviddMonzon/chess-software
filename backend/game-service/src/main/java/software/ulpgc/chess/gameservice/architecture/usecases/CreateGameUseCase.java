package software.ulpgc.chess.gameservice.architecture.usecases;

import software.ulpgc.chess.gameservice.architecture.model.Game;
import software.ulpgc.chess.gameservice.architecture.ports.GameStore;

import java.util.UUID;

public class CreateGameUseCase {
    private final GameStore store;

    public CreateGameUseCase(GameStore store) {
        this.store = store;
    }

    public String execute() {
        String id = UUID.randomUUID().toString();
        store.save(id, Game.initial());
        return id;
    }
}
