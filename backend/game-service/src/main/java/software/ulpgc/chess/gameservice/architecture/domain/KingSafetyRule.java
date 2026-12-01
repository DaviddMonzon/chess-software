package software.ulpgc.chess.gameservice.architecture.domain;

import software.ulpgc.chess.gameservice.architecture.model.Move;
import software.ulpgc.chess.gameservice.architecture.model.Position;

public class KingSafetyRule implements Rule {
    private final Position position;

    public KingSafetyRule(Position position) {
        this.position = position;
    }

    @Override
    public boolean allows(Move move) {
        return position.board().pieceAt(move.from())
                .map(piece -> !new AttackDetector(new NextPosition(position).after(move), piece.color().opposite()).givesCheck())
                .orElse(false);
    }
}
