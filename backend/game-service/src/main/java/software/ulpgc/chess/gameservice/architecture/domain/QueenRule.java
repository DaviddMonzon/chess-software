package software.ulpgc.chess.gameservice.architecture.domain;

import software.ulpgc.chess.gameservice.architecture.model.Move;
import software.ulpgc.chess.gameservice.architecture.model.Position;

public class QueenRule implements Rule {
    private final Position position;

    public QueenRule(Position position) {
        this.position = position;
    }

    @Override
    public boolean allows(Move move) {
        return new RookRule(position).allows(move) || new BishopRule(position).allows(move);
    }
}
