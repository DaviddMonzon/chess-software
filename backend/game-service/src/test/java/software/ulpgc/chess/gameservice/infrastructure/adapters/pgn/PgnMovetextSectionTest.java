package software.ulpgc.chess.gameservice.infrastructure.adapters.pgn;

import org.junit.jupiter.api.Test;
import software.ulpgc.chess.gameservice.architecture.model.GameResult;
import software.ulpgc.chess.gameservice.architecture.model.notation.AlgebraicMove;
import software.ulpgc.chess.gameservice.architecture.model.notation.Scoresheet;

import java.util.Arrays;
import java.util.Collections;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static software.ulpgc.chess.gameservice.architecture.model.GameResult.BlackWins;
import static software.ulpgc.chess.gameservice.architecture.model.GameResult.Unfinished;

public class PgnMovetextSectionTest {
    @Test
    void gameWithoutMovesIsOnlyTheTerminationMarker() {
        assertEquals("*", movetext(Unfinished));
    }

    @Test
    void moveNumbersPrecedeWhiteMoves() {
        assertEquals("1. e4 e5 2. Nf3 *", movetext(Unfinished, "e4", "e5", "Nf3"));
    }

    @Test
    void endsWithTheResultOfTheGame() {
        assertEquals("1. f3 e5 2. g4 Qh4# 0-1", movetext(BlackWins, "f3", "e5", "g4", "Qh4#"));
    }

    @Test
    void longGamesAreSplitInLinesShorterThanEightyCharacters() {
        String text = movetext(Unfinished, Collections.nCopies(60, "Nf3").toArray(String[]::new));
        assertTrue(text.lines().count() > 1);
        assertTrue(text.lines().allMatch(line -> line.length() < 80));
        assertEquals(60 + 30 + 1, text.split("\\s+").length);
    }

    private static String movetext(GameResult result, String... moves) {
        return new PgnMovetextSection(Scoresheet.of(Arrays.stream(moves).map(AlgebraicMove::new).toList(), result)).text();
    }
}
