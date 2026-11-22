package software.ulpgc.chess.gameservice.architecture.domain;

import software.ulpgc.chess.gameservice.architecture.model.Move;

public record KnightRule() implements Rule {
    @Override
    public boolean allows(Move move) {
        return Math.abs(move.fileOffset() * move.rankOffset()) == 2;
    }
}
