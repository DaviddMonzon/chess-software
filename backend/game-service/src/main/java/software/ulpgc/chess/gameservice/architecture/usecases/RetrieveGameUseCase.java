package software.ulpgc.chess.gameservice.architecture.usecases;

import software.ulpgc.chess.gameservice.architecture.domain.GameReplay;
import software.ulpgc.chess.gameservice.architecture.domain.GameStatusDetector;
import software.ulpgc.chess.gameservice.architecture.model.Game;
import software.ulpgc.chess.gameservice.architecture.model.GameOverview;
import software.ulpgc.chess.gameservice.architecture.model.Position;
import software.ulpgc.chess.gameservice.architecture.ports.GameStore;

public record RetrieveGameUseCase(GameStore store) {
    public GameOverview execute(String id) {
        return overviewOf(store.load(id).orElseThrow());
    }

    private GameOverview overviewOf(Game game) {
        Position position = new GameReplay(game).current();
        return new GameOverview(game.moves(), position.board(), position.state().turn(), new GameStatusDetector(position).status());
    }
}
