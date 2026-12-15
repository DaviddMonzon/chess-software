package software.ulpgc.chess.gameservice.infrastructure.adapters.pgn;

import org.junit.jupiter.api.Test;
import software.ulpgc.chess.gameservice.architecture.model.notation.AlgebraicMove;
import software.ulpgc.chess.gameservice.architecture.model.notation.Scoresheet;

import java.time.LocalDate;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static software.ulpgc.chess.gameservice.architecture.model.Color.White;
import static software.ulpgc.chess.gameservice.architecture.model.GameStatus.Checkmate;

public class PgnScoresheetSerializerTest {
    @Test
    void writesTheTagPairsAnEmptyLineAndTheMovetext() {
        Scoresheet foolsMate = Scoresheet.of(Stream.of("f3", "e5", "g4", "Qh4#").map(AlgebraicMove::new).toList(), White, Checkmate)
                .withWhite("magnus").withBlack("hikaru").withDate(LocalDate.of(2026, 12, 15));
        assertEquals("""
                [Event "?"]
                [Site "?"]
                [Date "2026.12.15"]
                [Round "-"]
                [White "magnus"]
                [Black "hikaru"]
                [Result "0-1"]

                1. f3 e5 2. g4 Qh4# 0-1
                """, new PgnScoresheetSerializer().serialize(foolsMate));
    }
}
