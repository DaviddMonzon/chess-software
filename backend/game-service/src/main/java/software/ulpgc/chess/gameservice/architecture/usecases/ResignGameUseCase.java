package software.ulpgc.chess.gameservice.architecture.usecases;

import software.ulpgc.chess.gameservice.architecture.domain.GameProgress;
import software.ulpgc.chess.gameservice.architecture.model.Color;
import software.ulpgc.chess.gameservice.architecture.model.Game;
import software.ulpgc.chess.gameservice.architecture.model.GameStatus;
import software.ulpgc.chess.gameservice.architecture.ports.GameStore;

public class ResignGameUseCase {
    private final GameStore store;

    public ResignGameUseCase(GameStore store) {
        this.store = store;
    }

    public GameStatus execute(String id, Color color) {
        synchronized (store) {
            Game game = store.load(id).orElseThrow(() -> new GameNotFoundException(id));
            if (new GameProgress(game).isOver()) throw new GameOverException(id);
            store.save(id, game.resign(color));
            return GameStatus.resignationOf(color);
        }
    }
}
