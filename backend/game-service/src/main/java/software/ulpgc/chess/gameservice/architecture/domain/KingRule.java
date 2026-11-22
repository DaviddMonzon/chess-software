package software.ulpgc.chess.gameservice.architecture.domain;

import software.ulpgc.chess.gameservice.architecture.model.Move;

public record KingRule() implements Rule {
    @Override
    public boolean allows(Move move) {
        return Math.max(Math.abs(move.fileOffset()), Math.abs(move.rankOffset())) == 1;
    }
}
