package software.ulpgc.chess.gameservice.architecture.usecases;

import software.ulpgc.chess.gameservice.architecture.domain.GameReplay;
import software.ulpgc.chess.gameservice.architecture.domain.GameStatusDetector;
import software.ulpgc.chess.gameservice.architecture.model.Game;
import software.ulpgc.chess.gameservice.architecture.model.GameOverview;
import software.ulpgc.chess.gameservice.architecture.model.Position;
import software.ulpgc.chess.gameservice.architecture.ports.GameStore;

public class RetrieveGameUseCase {
    private final GameStore store;

    public RetrieveGameUseCase(GameStore store) {
        this.store = store;
    }

    public GameOverview execute(String id) {
        return overviewOf(store.load(id).orElseThrow(() -> new GameNotFoundException(id)));
    }

    private GameOverview overviewOf(Game game) {
        Position position = new GameReplay(game).current();
        return new GameOverview(game.moves(), position.board(), position.state().turn(), new GameStatusDetector(position).status());
    }
}
