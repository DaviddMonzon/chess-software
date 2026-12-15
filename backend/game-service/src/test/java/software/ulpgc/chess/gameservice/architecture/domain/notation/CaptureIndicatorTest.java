package software.ulpgc.chess.gameservice.architecture.domain.notation;

import org.junit.jupiter.api.Test;
import software.ulpgc.chess.gameservice.architecture.domain.NextPosition;
import software.ulpgc.chess.gameservice.architecture.model.Move;
import software.ulpgc.chess.gameservice.architecture.model.Position;

import java.util.Arrays;

import static org.junit.jupiter.api.Assertions.assertEquals;

public class CaptureIndicatorTest {
    @Test
    void quietMoveHasNoIndicator() {
        assertEquals("", new CaptureIndicator(Position.initial(), Move.of("g1", "f3")).text());
    }

    @Test
    void captureIsMarkedWithX() {
        assertEquals("x", new CaptureIndicator(play("e2e4", "d7d5"), Move.of("e4", "d5")).text());
    }

    @Test
    void enPassantIsMarkedWithX() {
        assertEquals("x", new CaptureIndicator(play("e2e4", "a7a6", "e4e5", "d7d5"), Move.of("e5", "d6")).text());
    }

    private static Position play(String... moves) {
        return Arrays.stream(moves)
                .map(move -> Move.of(move.substring(0, 2), move.substring(2)))
                .reduce(Position.initial(), (position, move) -> new NextPosition(position).after(move), (first, second) -> second);
    }
}
