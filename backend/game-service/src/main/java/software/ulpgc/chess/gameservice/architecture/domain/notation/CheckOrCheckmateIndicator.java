package software.ulpgc.chess.gameservice.architecture.domain.notation;

import software.ulpgc.chess.gameservice.architecture.domain.GameStatusDetector;
import software.ulpgc.chess.gameservice.architecture.model.Position;

public class CheckOrCheckmateIndicator {
    private final Position positionAfterMove;

    public CheckOrCheckmateIndicator(Position positionAfterMove) {
        this.positionAfterMove = positionAfterMove;
    }

    public String text() {
        return switch (new GameStatusDetector(positionAfterMove).status()) {
            case Check -> "+";
            case Checkmate -> "#";
            default -> "";
        };
    }
}
