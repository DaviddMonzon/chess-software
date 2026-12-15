package software.ulpgc.chess.gameservice.infrastructure.adapters.pgn;

import org.junit.jupiter.api.Test;
import software.ulpgc.chess.gameservice.architecture.model.Color;
import software.ulpgc.chess.gameservice.architecture.model.GameStatus;
import software.ulpgc.chess.gameservice.architecture.model.notation.AlgebraicMove;
import software.ulpgc.chess.gameservice.architecture.model.notation.Scoresheet;

import java.util.Arrays;
import java.util.Collections;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static software.ulpgc.chess.gameservice.architecture.model.Color.Black;
import static software.ulpgc.chess.gameservice.architecture.model.Color.White;
import static software.ulpgc.chess.gameservice.architecture.model.GameStatus.Checkmate;
import static software.ulpgc.chess.gameservice.architecture.model.GameStatus.Ongoing;

public class PgnMovetextSectionTest {
    @Test
    void gameWithoutMovesIsOnlyTheTerminationMarker() {
        assertEquals("*", movetext(White, Ongoing));
    }

    @Test
    void moveNumbersPrecedeWhiteMoves() {
        assertEquals("1. e4 e5 2. Nf3 *", movetext(Black, Ongoing, "e4", "e5", "Nf3"));
    }

    @Test
    void endsWithTheResultOfTheGame() {
        assertEquals("1. f3 e5 2. g4 Qh4# 0-1", movetext(White, Checkmate, "f3", "e5", "g4", "Qh4#"));
    }

    @Test
    void longGamesAreSplitInLinesShorterThanEightyCharacters() {
        String text = movetext(White, Ongoing, Collections.nCopies(60, "Nf3").toArray(String[]::new));
        assertTrue(text.lines().count() > 1);
        assertTrue(text.lines().allMatch(line -> line.length() < 80));
        assertEquals(60 + 30 + 1, text.split("\\s+").length);
    }

    private static String movetext(Color turn, GameStatus status, String... moves) {
        return new PgnMovetextSection(Scoresheet.of(Arrays.stream(moves).map(AlgebraicMove::new).toList(), turn, status)).text();
    }
}
