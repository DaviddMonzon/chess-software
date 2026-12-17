package software.ulpgc.chess.gameservice.architecture.domain;

import org.junit.jupiter.api.Test;
import software.ulpgc.chess.gameservice.architecture.model.Position;

import static org.junit.jupiter.api.Assertions.assertEquals;

public class PerftTest {
    private static final Position KIWIPETE = new FenPosition("r3k2r/p1ppqpb1/bn2pnp1/3PN3/1p2P3/2N2Q1p/PPPBBPPP/R3K2R w KQkq - 0 1").position();
    private static final Position POSITION_3 = new FenPosition("8/2p5/3p4/KP5r/1R3p1k/8/4P1P1/8 w - - 0 1").position();
    private static final Position POSITION_4 = new FenPosition("r3k2r/Pppp1ppp/1b3nbN/nP6/BBP1P3/q4N2/Pp1P2PP/R2Q1RK1 w kq - 0 1").position();
    private static final Position POSITION_5 = new FenPosition("rnbq1k1r/pp1Pbppp/2p5/8/2B5/8/PPP1NnPP/RNBQK2R w KQ - 1 8").position();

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

    @Test
    void kiwipeteHasFortyEightMovesAtDepthOne() {
        assertEquals(48, perft(KIWIPETE, 1));
    }

    @Test
    void kiwipeteHasTwoThousandThirtyNineMovesAtDepthTwo() {
        assertEquals(2039, perft(KIWIPETE, 2));
    }

    @Test
    void positionThreeHasTwoThousandEightHundredTwelveMovesAtDepthThree() {
        assertEquals(2812, perft(POSITION_3, 3));
    }

    @Test
    void positionFourHasTwoHundredSixtyFourMovesAtDepthTwo() {
        assertEquals(264, perft(POSITION_4, 2));
    }

    @Test
    void positionFiveHasOneThousandFourHundredEightySixMovesAtDepthTwo() {
        assertEquals(1486, perft(POSITION_5, 2));
    }

    private long perft(Position position, int depth) {
        return depth == 0 ? 1 : new LegalMoves(position).all().stream()
                .mapToLong(move -> perft(new NextPosition(position).after(move), depth - 1))
                .sum();
    }
}
