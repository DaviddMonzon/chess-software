package software.ulpgc.chess.gameservice.architecture.domain;

import software.ulpgc.chess.gameservice.architecture.model.Move;
import software.ulpgc.chess.gameservice.architecture.model.Position;

public class RookRule implements Rule {
    private final Position position;

    public RookRule(Position position) {
        this.position = position;
    }

    @Override
    public boolean allows(Move move) {
        return move.isStraight() && position.board().isPathClear(move.from(), move.to());
    }
}
