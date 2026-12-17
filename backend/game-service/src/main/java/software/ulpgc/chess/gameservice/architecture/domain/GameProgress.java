package software.ulpgc.chess.gameservice.architecture.domain;

import software.ulpgc.chess.gameservice.architecture.model.Game;
import software.ulpgc.chess.gameservice.architecture.model.GameStatus;
import software.ulpgc.chess.gameservice.architecture.model.Position;

public class GameProgress {
    private final Game game;
    private final Position current;

    public GameProgress(Game game) {
        this(game, new GameReplay(game).current());
    }

    public GameProgress(Game game, Position current) {
        this.game = game;
        this.current = current;
    }

    public GameStatus status() {
        return game.resignedBy().map(GameStatus::resignationOf).orElseGet(this::boardStatus);
    }

    public boolean isOver() {
        return status().isOver();
    }

    private GameStatus boardStatus() {
        return new GameStatusDetector(current).status();
    }
}
