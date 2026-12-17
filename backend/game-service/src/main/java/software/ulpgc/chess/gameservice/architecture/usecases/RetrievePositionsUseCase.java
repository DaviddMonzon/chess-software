package software.ulpgc.chess.gameservice.architecture.usecases;

import software.ulpgc.chess.gameservice.architecture.domain.GameReplay;
import software.ulpgc.chess.gameservice.architecture.model.Position;
import software.ulpgc.chess.gameservice.architecture.ports.GameStore;

import java.util.List;

public class RetrievePositionsUseCase {
    private final GameStore store;

    public RetrievePositionsUseCase(GameStore store) {
        this.store = store;
    }

    public List<Position> execute(String id) {
        return new GameReplay(store.load(id).orElseThrow(() -> new GameNotFoundException(id))).positions().toList();
    }
}
