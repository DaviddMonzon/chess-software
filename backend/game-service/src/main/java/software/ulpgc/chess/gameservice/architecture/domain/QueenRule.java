package software.ulpgc.chess.gameservice.architecture.domain;

import software.ulpgc.chess.gameservice.architecture.model.Move;
import software.ulpgc.chess.gameservice.architecture.model.Position;

public record QueenRule(Position position) implements Rule {
    @Override
    public boolean allows(Move move) {
        return new RookRule(position).allows(move) || new BishopRule(position).allows(move);
    }
}
