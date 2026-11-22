package software.ulpgc.chess.gameservice.architecture.domain;

import software.ulpgc.chess.gameservice.architecture.model.Move;
import software.ulpgc.chess.gameservice.architecture.model.Position;

public record BishopRule(Position position) implements Rule {
    @Override
    public boolean allows(Move move) {
        return move.isDiagonal() && position.board().isPathClear(move.from(), move.to());
    }
}
