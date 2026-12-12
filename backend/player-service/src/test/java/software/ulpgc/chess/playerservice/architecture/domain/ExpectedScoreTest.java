package software.ulpgc.chess.playerservice.architecture.domain;

import org.junit.jupiter.api.Test;
import software.ulpgc.chess.playerservice.architecture.model.Player;

import static org.junit.jupiter.api.Assertions.assertEquals;

public class ExpectedScoreTest {
    @Test
    void equalRatingsExpectHalfAPoint() {
        assertEquals(0.5, new ExpectedScore(rated(1500), rated(1500)).value(), 1e-9);
    }

    @Test
    void higherRatedPlayerExpectsMore() {
        assertEquals(0.7597, new ExpectedScore(rated(1200), rated(1000)).value(), 1e-4);
    }

    @Test
    void lowerRatedPlayerExpectsTheRest() {
        assertEquals(0.2403, new ExpectedScore(rated(1000), rated(1200)).value(), 1e-4);
    }

    @Test
    void differenceAboveFourHundredCountsAsFourHundred() {
        assertEquals(new ExpectedScore(rated(1400), rated(1000)).value(), new ExpectedScore(rated(2000), rated(1000)).value(), 1e-9);
    }

    @Test
    void differenceIsNotCappedFromTwoThousandSixHundredFifty() {
        assertEquals(0.9825, new ExpectedScore(rated(2700), rated(2000)).value(), 1e-4);
    }

    @Test
    void differenceIsCappedJustBelowTwoThousandSixHundredFifty() {
        assertEquals(0.9091, new ExpectedScore(rated(2649), rated(2000)).value(), 1e-4);
    }

    @Test
    void differenceIsNotCappedAtTwoThousandSixHundredFifty() {
        assertEquals(0.9768, new ExpectedScore(rated(2650), rated(2000)).value(), 1e-4);
    }

    @Test
    void lowerRatedOpponentOfATopPlayerStillHasTheCap() {
        assertEquals(0.0909, new ExpectedScore(rated(2000), rated(2700)).value(), 1e-4);
    }

    private static Player rated(int rating) {
        return new Player("Magnus", rating, rating, 0, 0, 0);
    }
}
