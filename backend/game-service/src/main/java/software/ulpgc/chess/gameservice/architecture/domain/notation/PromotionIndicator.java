package software.ulpgc.chess.gameservice.architecture.domain.notation;

import software.ulpgc.chess.gameservice.architecture.model.Move;

public class PromotionIndicator {
    private final Move move;

    public PromotionIndicator(Move move) {
        this.move = move;
    }

    public String text() {
        return move.promotion().map(piece -> "=" + new AbbreviatedPieceName(piece).text()).orElse("");
    }
}
