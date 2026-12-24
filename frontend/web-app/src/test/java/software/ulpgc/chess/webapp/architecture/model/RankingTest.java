package software.ulpgc.chess.webapp.architecture.model;

import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.OptionalInt;

import static org.junit.jupiter.api.Assertions.assertEquals;

class RankingTest {
    private final Ranking ranking = new Ranking(List.of(new Player("carla_v", 1702, 1710, 30, 5, 6, 41), new Player("david_ms", 1512, 1540, 7, 2, 5, 14)));

    @Test
    void positionStartsAtOneAndIgnoresCapitals() {
        assertEquals(OptionalInt.of(1), ranking.positionOf("carla_v"));
        assertEquals(OptionalInt.of(2), ranking.positionOf("David_MS"));
    }

    @Test
    void playerOutsideTheRankingHasNoPosition() {
        assertEquals(OptionalInt.empty(), ranking.positionOf("nuevo"));
    }
}
