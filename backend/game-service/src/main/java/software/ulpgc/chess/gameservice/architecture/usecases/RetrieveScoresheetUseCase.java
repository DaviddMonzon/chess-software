package software.ulpgc.chess.gameservice.architecture.usecases;

import software.ulpgc.chess.gameservice.architecture.domain.GameProgress;
import software.ulpgc.chess.gameservice.architecture.domain.GameReplay;
import software.ulpgc.chess.gameservice.architecture.domain.notation.AlgebraicMoveFormatter;
import software.ulpgc.chess.gameservice.architecture.model.Game;
import software.ulpgc.chess.gameservice.architecture.model.GameResult;
import software.ulpgc.chess.gameservice.architecture.model.Position;
import software.ulpgc.chess.gameservice.architecture.model.notation.AlgebraicMove;
import software.ulpgc.chess.gameservice.architecture.model.notation.Scoresheet;
import software.ulpgc.chess.gameservice.architecture.ports.GameStore;

import java.util.List;
import java.util.stream.IntStream;

public class RetrieveScoresheetUseCase {
    private final GameStore store;

    public RetrieveScoresheetUseCase(GameStore store) {
        this.store = store;
    }

    public Scoresheet execute(String id) {
        return scoresheetOf(store.load(id).orElseThrow(() -> new GameNotFoundException(id)));
    }

    private Scoresheet scoresheetOf(Game game) {
        List<Position> positions = new GameReplay(game).positions().toList();
        return Scoresheet.of(algebraicMoves(game, positions), GameResult.of(new GameProgress(game, positions.getLast()).status(), positions.getLast().state().turn()));
    }

    private List<AlgebraicMove> algebraicMoves(Game game, List<Position> positions) {
        return IntStream.range(0, game.moves().size())
                .mapToObj(index -> new AlgebraicMoveFormatter(positions.get(index), game.moves().get(index)).format())
                .toList();
    }
}
