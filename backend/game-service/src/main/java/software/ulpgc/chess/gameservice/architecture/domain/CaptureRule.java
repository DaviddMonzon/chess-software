package software.ulpgc.chess.gameservice.architecture.domain;

import software.ulpgc.chess.gameservice.architecture.model.Move;
import software.ulpgc.chess.gameservice.architecture.model.Position;

public record CaptureRule(Position position) implements Rule {
    @Override
    public boolean allows(Move move) {
        return position.board().pieceAt(move.to())
                .map(piece -> piece.color() != position.state().turn())
                .orElse(true);
    }
}
