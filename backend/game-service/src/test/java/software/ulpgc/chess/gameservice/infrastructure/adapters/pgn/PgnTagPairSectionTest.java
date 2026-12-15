package software.ulpgc.chess.gameservice.infrastructure.adapters.pgn;

import org.junit.jupiter.api.Test;
import software.ulpgc.chess.gameservice.architecture.model.notation.Scoresheet;

import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static software.ulpgc.chess.gameservice.architecture.model.Color.Black;
import static software.ulpgc.chess.gameservice.architecture.model.Color.White;
import static software.ulpgc.chess.gameservice.architecture.model.GameStatus.Checkmate;
import static software.ulpgc.chess.gameservice.architecture.model.GameStatus.Ongoing;

public class PgnTagPairSectionTest {
    @Test
    void writesTheSevenTagRosterInItsOrder() {
        Scoresheet scoresheet = Scoresheet.of(List.of(), Black, Checkmate)
                .withWhite("magnus").withBlack("hikaru").withDate(LocalDate.of(2026, 12, 5));
        assertEquals("""
                [Event "?"]
                [Site "?"]
                [Date "2026.12.05"]
                [Round "-"]
                [White "magnus"]
                [Black "hikaru"]
                [Result "1-0"]""", new PgnTagPairSection(scoresheet).text());
    }

    @Test
    void unknownPlayersAndDateUseQuestionMarks() {
        String section = new PgnTagPairSection(Scoresheet.of(List.of(), White, Ongoing)).text();
        assertTrue(section.contains("[Date \"????.??.??\"]"));
        assertTrue(section.contains("[White \"?\"]"));
        assertTrue(section.contains("[Black \"?\"]"));
        assertTrue(section.contains("[Result \"*\"]"));
    }

    @Test
    void quotesAndBackslashesAreEscaped() {
        String section = new PgnTagPairSection(Scoresheet.of(List.of(), White, Ongoing).withWhite("a\"b\\c")).text();
        assertTrue(section.contains("[White \"a\\\"b\\\\c\"]"));
    }
}
