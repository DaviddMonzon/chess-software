package software.ulpgc.chess.gameservice.architecture.model.notation;

import software.ulpgc.chess.gameservice.architecture.model.Color;
import software.ulpgc.chess.gameservice.architecture.model.GameStatus;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public record Scoresheet(Optional<String> white, Optional<String> black, Optional<LocalDate> date,
                         List<AlgebraicMove> moves, Color turn, GameStatus status) {
    public Scoresheet {
        moves = List.copyOf(moves);
    }

    public static Scoresheet of(List<AlgebraicMove> moves, Color turn, GameStatus status) {
        return new Scoresheet(Optional.empty(), Optional.empty(), Optional.empty(), moves, turn, status);
    }

    public Scoresheet withWhite(String white) {
        return new Scoresheet(Optional.of(white), black, date, moves, turn, status);
    }

    public Scoresheet withBlack(String black) {
        return new Scoresheet(white, Optional.of(black), date, moves, turn, status);
    }

    public Scoresheet withDate(LocalDate date) {
        return new Scoresheet(white, black, Optional.of(date), moves, turn, status);
    }
}
