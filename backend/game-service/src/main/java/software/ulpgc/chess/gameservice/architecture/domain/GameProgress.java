package software.ulpgc.chess.gameservice.architecture.domain;

import software.ulpgc.chess.gameservice.architecture.model.Game;
import software.ulpgc.chess.gameservice.architecture.model.GameStatus;

public class GameProgress {
    private final Game game;

    public GameProgress(Game game) {
        this.game = game;
    }

    public GameStatus status() {
        return game.resignedBy().map(GameStatus::resignationOf).orElseGet(this::boardStatus);
    }

    public boolean isOver() {
        return status().isOver();
    }

    private GameStatus boardStatus() {
        return new GameStatusDetector(new GameReplay(game).current()).status();
    }
}
