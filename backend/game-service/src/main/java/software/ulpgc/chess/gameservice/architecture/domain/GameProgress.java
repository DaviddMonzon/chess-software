package software.ulpgc.chess.gameservice.architecture.domain;

import software.ulpgc.chess.gameservice.architecture.model.Game;
import software.ulpgc.chess.gameservice.architecture.model.GameStatus;
import software.ulpgc.chess.gameservice.architecture.model.Position;

import java.util.List;

public class GameProgress {
    private final Game game;
    private final List<Position> positions;

    public GameProgress(Game game) {
        this(game, new GameReplay(game).positions().toList());
    }

    public GameProgress(Game game, List<Position> positions) {
        this.game = game;
        this.positions = List.copyOf(positions);
    }

    public GameStatus status() {
        return game.resignedBy().map(GameStatus::resignationOf).orElseGet(this::boardStatus);
    }

    public boolean isOver() {
        return status().isOver();
    }

    private GameStatus boardStatus() {
        GameStatus status = new GameStatusDetector(positions.getLast()).status();
        return status.isOver() ? status : automaticDrawOr(status);
    }

    private GameStatus automaticDrawOr(GameStatus status) {
        if (new FivefoldRepetition(positions).exists()) return GameStatus.FivefoldRepetition;
        return new SeventyFiveMoveRule(positions).applies() ? GameStatus.SeventyFiveMoveRule : status;
    }
}
