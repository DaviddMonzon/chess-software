package software.ulpgc.chess.gameservice.infrastructure.adapters.pgn;

import software.ulpgc.chess.gameservice.architecture.model.Color;
import software.ulpgc.chess.gameservice.architecture.model.notation.Scoresheet;

public class PgnGameTerminationMarker {
    private final Scoresheet scoresheet;

    public PgnGameTerminationMarker(Scoresheet scoresheet) {
        this.scoresheet = scoresheet;
    }

    public String text() {
        return switch (scoresheet.status()) {
            case Checkmate -> scoresheet.turn() == Color.White ? "0-1" : "1-0";
            case WhiteResigned -> "0-1";
            case BlackResigned -> "1-0";
            case Stalemate -> "1/2-1/2";
            case Ongoing, Check -> "*";
        };
    }
}
