package software.ulpgc.chess.gameservice.architecture.usecases;

import software.ulpgc.chess.gameservice.architecture.domain.GameProgress;
import software.ulpgc.chess.gameservice.architecture.domain.GameReplay;
import software.ulpgc.chess.gameservice.architecture.domain.LegalMoves;
import software.ulpgc.chess.gameservice.architecture.model.Game;
import software.ulpgc.chess.gameservice.architecture.model.GameOverview;
import software.ulpgc.chess.gameservice.architecture.model.GameStatus;
import software.ulpgc.chess.gameservice.architecture.model.Move;
import software.ulpgc.chess.gameservice.architecture.model.Position;
import software.ulpgc.chess.gameservice.architecture.ports.GameStore;

import java.util.List;

public class RetrieveGameUseCase {
    private final GameStore store;

    public RetrieveGameUseCase(GameStore store) {
        this.store = store;
    }

    public GameOverview execute(String id) {
        return overviewOf(store.load(id).orElseThrow(() -> new GameNotFoundException(id)));
    }

    private GameOverview overviewOf(Game game) {
        List<Position> positions = new GameReplay(game).positions().toList();
        Position position = positions.getLast();
        GameStatus status = new GameProgress(game, positions).status();
        return new GameOverview(game.moves(), position.board(), position.state().turn(), status, legalMovesOf(position, status));
    }

    private List<Move> legalMovesOf(Position position, GameStatus status) {
        return status.isOver() ? List.of() : new LegalMoves(position).all();
    }
}
