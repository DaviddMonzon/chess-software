package software.ulpgc.chess.gameservice.architecture.model;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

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
}
