package software.ulpgc.chess.gameservice.architecture.domain.notation;

import software.ulpgc.chess.gameservice.architecture.domain.AttackDetector;
import software.ulpgc.chess.gameservice.architecture.domain.LegalMoves;
import software.ulpgc.chess.gameservice.architecture.model.Position;

public class CheckOrCheckmateIndicator {
    private final Position positionAfterMove;

    public CheckOrCheckmateIndicator(Position positionAfterMove) {
        this.positionAfterMove = positionAfterMove;
    }

    public String text() {
        return isCheck() ? checkSymbol() : "";
    }

    private String checkSymbol() {
        return new LegalMoves(positionAfterMove).isEmpty() ? "#" : "+";
    }

    private boolean isCheck() {
        return new AttackDetector(positionAfterMove, positionAfterMove.state().turn().opposite()).givesCheck();
    }
}
