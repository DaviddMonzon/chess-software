package software.ulpgc.chess.matchservice.architecture.model;

import java.util.Optional;

public record GameOverview(Color turn, int moveCount, Optional<GameResult> result) {
    public boolean hasMoves() {
        return moveCount > 0;
    }
}
