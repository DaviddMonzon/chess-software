package software.ulpgc.chess.gameservice.architecture.usecases;

import software.ulpgc.chess.gameservice.architecture.domain.GameProgress;
import software.ulpgc.chess.gameservice.architecture.domain.GameReplay;
import software.ulpgc.chess.gameservice.architecture.domain.GameStatusDetector;
import software.ulpgc.chess.gameservice.architecture.domain.MoveValidator;
import software.ulpgc.chess.gameservice.architecture.domain.NextPosition;
import software.ulpgc.chess.gameservice.architecture.model.Game;
import software.ulpgc.chess.gameservice.architecture.model.GameStatus;
import software.ulpgc.chess.gameservice.architecture.model.Move;
import software.ulpgc.chess.gameservice.architecture.model.Position;
import software.ulpgc.chess.gameservice.architecture.ports.GameStore;

public class MakeMoveUseCase {
    private final GameStore store;

    public MakeMoveUseCase(GameStore store) {
        this.store = store;
    }

    public GameStatus execute(String id, Move move) {
        synchronized (store) {
            Game game = store.load(id).orElseThrow(() -> new GameNotFoundException(id));
            Position position = new GameReplay(game).current();
            if (new GameProgress(game, position).isOver()) throw new GameOverException(id);
            if (!new MoveValidator(position).isLegal(move)) throw new IllegalMoveException();
            store.save(id, game.with(move));
            return new GameStatusDetector(new NextPosition(position).after(move)).status();
        }
    }
}
