package software.ulpgc.chess.gameservice.architecture.domain;

import software.ulpgc.chess.gameservice.architecture.model.Move;
import software.ulpgc.chess.gameservice.architecture.model.Position;

public class TurnRule implements Rule {
    private final Position position;

    public TurnRule(Position position) {
        this.position = position;
    }

    @Override
    public boolean allows(Move move) {
        return position.board().pieceAt(move.from())
                .map(piece -> piece.color() == position.state().turn())
                .orElse(false);
    }
}
