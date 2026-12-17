package software.ulpgc.chess.gameservice.architecture.usecases;

import software.ulpgc.chess.gameservice.architecture.domain.GameProgress;
import software.ulpgc.chess.gameservice.architecture.domain.GameReplay;
import software.ulpgc.chess.gameservice.architecture.domain.MoveValidator;
import software.ulpgc.chess.gameservice.architecture.domain.NextPosition;
import software.ulpgc.chess.gameservice.architecture.model.Game;
import software.ulpgc.chess.gameservice.architecture.model.GameStatus;
import software.ulpgc.chess.gameservice.architecture.model.Move;
import software.ulpgc.chess.gameservice.architecture.model.Position;
import software.ulpgc.chess.gameservice.architecture.ports.GameStore;

import java.util.List;
import java.util.stream.Stream;

public class MakeMoveUseCase {
    private final GameStore store;

    public MakeMoveUseCase(GameStore store) {
        this.store = store;
    }

    public GameStatus execute(String id, Move move) {
        synchronized (store) {
            Game game = store.load(id).orElseThrow(() -> new GameNotFoundException(id));
            List<Position> positions = new GameReplay(game).positions().toList();
            if (new GameProgress(game, positions).isOver()) throw new GameOverException(id);
            if (!new MoveValidator(positions.getLast()).isLegal(move)) throw new IllegalMoveException();
            store.save(id, game.with(move));
            return new GameProgress(game.with(move), positionsAfter(positions, move)).status();
        }
    }

    private static List<Position> positionsAfter(List<Position> positions, Move move) {
        return Stream.concat(positions.stream(), Stream.of(new NextPosition(positions.getLast()).after(move))).toList();
    }
}
