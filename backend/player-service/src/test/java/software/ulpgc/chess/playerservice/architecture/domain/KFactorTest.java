package software.ulpgc.chess.playerservice.architecture.domain;

import org.junit.jupiter.api.Test;
import software.ulpgc.chess.playerservice.architecture.model.Player;

import static org.junit.jupiter.api.Assertions.assertEquals;

public class KFactorTest {
    @Test
    void isFortyDuringTheFirstThirtyGames() {
        assertEquals(40, new KFactor(new Player("Magnus", 2500, 2500, 29, 0, 0)).value());
    }

    @Test
    void isTwentyAfterThirtyGamesBelowTwoThousandFourHundred() {
        assertEquals(20, new KFactor(new Player("Magnus", 2399, 2399, 10, 10, 10)).value());
    }

    @Test
    void isTenOnceTheRatingReachedTwoThousandFourHundred() {
        assertEquals(10, new KFactor(new Player("Magnus", 2400, 2400, 10, 10, 10)).value());
    }

    @Test
    void staysTenAfterDroppingBelowTwoThousandFourHundred() {
        assertEquals(10, new KFactor(new Player("Magnus", 2300, 2400, 10, 10, 10)).value());
    }
}
