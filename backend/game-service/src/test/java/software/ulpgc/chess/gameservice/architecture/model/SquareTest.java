package software.ulpgc.chess.gameservice.architecture.model;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class SquareTest {
    @Test
    void atReadsFileAndRank() {
        assertEquals(new Square(File.E, Rank.R4), Square.at("e4"));
    }

    @Test
    void atReadsBoardCorners() {
        assertEquals(new Square(File.A, Rank.R1), Square.at("a1"));
        assertEquals(new Square(File.H, Rank.R8), Square.at("h8"));
    }

    @Test
    void cornersOfTheFirstRankHaveDifferentColors() {
        assertFalse(Square.at("a1").isLight());
        assertTrue(Square.at("h1").isLight());
    }

    @Test
    void atRejectsSquareOutsideBoard() {
        assertThrows(IllegalArgumentException.class, () -> Square.at("i9"));
    }

    @Test
    void atRejectsSquareWithExtraCharacters() {
        assertEquals("Invalid square: e10", assertThrows(IllegalArgumentException.class, () -> Square.at("e10")).getMessage());
    }

    @Test
    void atRejectsIncompleteSquare() {
        assertEquals("Invalid square: e", assertThrows(IllegalArgumentException.class, () -> Square.at("e")).getMessage());
    }

    @Test
    void nameIsFileLetterAndRankNumber() {
        assertEquals("e4", new Square(File.E, Rank.R4).name());
    }

    @Test
    void nameIsTheReverseOfAt() {
        assertEquals("h8", Square.at("h8").name());
    }

    @Test
    void towardsStepsOneSquareAlongAFile() {
        assertEquals(Square.at("e5"), Square.at("e4").towards(Square.at("e8")));
    }

    @Test
    void towardsStepsOneSquareDiagonally() {
        assertEquals(Square.at("c3"), Square.at("d4").towards(Square.at("a1")));
    }

    @Test
    void towardsStaysOnTheTargetSquare() {
        assertEquals(Square.at("e4"), Square.at("e4").towards(Square.at("e4")));
    }

    @Test
    void allReturnsTheSixtyFourSquaresOfTheBoard() {
        assertEquals(64, Square.all().distinct().count());
    }
}
