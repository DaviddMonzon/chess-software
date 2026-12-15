package software.ulpgc.chess.gameservice.architecture.domain.notation;

import org.junit.jupiter.api.Test;
import software.ulpgc.chess.gameservice.architecture.domain.NextPosition;
import software.ulpgc.chess.gameservice.architecture.model.Move;
import software.ulpgc.chess.gameservice.architecture.model.Position;

import java.util.Arrays;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class CastlingNotationTest {
    private final Position readyToCastle = play("e2e4", "e7e5", "g1f3", "b8c6", "f1c4", "d7d6", "d2d3", "c8g4", "b1c3", "d8d7", "c1e3");

    @Test
    void kingsideCastlingIsWrittenWithLetterO() {
        CastlingNotation castling = new CastlingNotation(play("e2e4", "e7e5", "g1f3", "b8c6", "f1c4", "g8f6"), Move.of("e1", "g1"));
        assertTrue(castling.isCastling());
        assertEquals("O-O", castling.text());
    }

    @Test
    void queensideCastlingIsWrittenWithThreeLettersO() {
        CastlingNotation castling = new CastlingNotation(readyToCastle, Move.of("e8", "c8"));
        assertTrue(castling.isCastling());
        assertEquals("O-O-O", castling.text());
    }

    @Test
    void kingStepIsNotCastling() {
        assertFalse(new CastlingNotation(play("e2e4", "e7e5"), Move.of("e1", "e2")).isCastling());
    }

    @Test
    void otherPieceMovingTwoFilesIsNotCastling() {
        assertFalse(new CastlingNotation(play("d2d4", "e7e5"), Move.of("c1", "e3")).isCastling());
    }

    private static Position play(String... moves) {
        return Arrays.stream(moves)
                .map(move -> Move.of(move.substring(0, 2), move.substring(2)))
                .reduce(Position.initial(), (position, move) -> new NextPosition(position).after(move), (first, second) -> second);
    }
}
