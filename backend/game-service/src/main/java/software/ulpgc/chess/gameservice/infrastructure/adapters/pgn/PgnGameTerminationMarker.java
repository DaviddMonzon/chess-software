package software.ulpgc.chess.gameservice.infrastructure.adapters.pgn;

import software.ulpgc.chess.gameservice.architecture.model.notation.Scoresheet;

public class PgnGameTerminationMarker {
    private final Scoresheet scoresheet;

    public PgnGameTerminationMarker(Scoresheet scoresheet) {
        this.scoresheet = scoresheet;
    }

    public String text() {
        return switch (scoresheet.result()) {
            case WhiteWins -> "1-0";
            case BlackWins -> "0-1";
            case Draw -> "1/2-1/2";
            case Unfinished -> "*";
        };
    }
}
