package software.ulpgc.chess.gameservice.architecture.domain;

import org.junit.jupiter.api.Test;
import software.ulpgc.chess.gameservice.architecture.model.Position;

import static org.junit.jupiter.api.Assertions.assertEquals;

public class PerftTest {
    @Test
    void initialPositionHasTwentyMovesAtDepthOne() {
        assertEquals(20, perft(Position.initial(), 1));
    }

    @Test
    void initialPositionHasFourHundredMovesAtDepthTwo() {
        assertEquals(400, perft(Position.initial(), 2));
    }

    @Test
    void initialPositionHasEightThousandNineHundredTwoMovesAtDepthThree() {
        assertEquals(8902, perft(Position.initial(), 3));
    }

    private long perft(Position position, int depth) {
        return depth == 0 ? 1 : new LegalMoves(position).all().stream()
                .mapToLong(move -> perft(new NextPosition(position).after(move), depth - 1))
                .sum();
    }
}
