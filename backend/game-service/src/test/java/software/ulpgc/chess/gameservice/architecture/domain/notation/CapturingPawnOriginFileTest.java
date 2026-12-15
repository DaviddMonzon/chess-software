package software.ulpgc.chess.gameservice.architecture.domain.notation;

import org.junit.jupiter.api.Test;
import software.ulpgc.chess.gameservice.architecture.domain.NextPosition;
import software.ulpgc.chess.gameservice.architecture.model.Move;
import software.ulpgc.chess.gameservice.architecture.model.Position;

import java.util.Arrays;

import static org.junit.jupiter.api.Assertions.assertEquals;

public class CapturingPawnOriginFileTest {
    @Test
    void pawnCaptureShowsTheFileItCameFrom() {
        assertEquals("e", new CapturingPawnOriginFile(play("e2e4", "d7d5"), Move.of("e4", "d5")).text());
    }

    @Test
    void pawnAdvanceShowsNoFile() {
        assertEquals("", new CapturingPawnOriginFile(Position.initial(), Move.of("e2", "e4")).text());
    }

    @Test
    void pieceCaptureShowsNoFile() {
        assertEquals("", new CapturingPawnOriginFile(play("e2e4", "d7d5", "e4d5"), Move.of("d8", "d5")).text());
    }

    private static Position play(String... moves) {
        return Arrays.stream(moves)
                .map(move -> Move.of(move.substring(0, 2), move.substring(2)))
                .reduce(Position.initial(), (position, move) -> new NextPosition(position).after(move), (first, second) -> second);
    }
}
