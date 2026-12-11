package software.ulpgc.chess.playerservice.architecture.domain;

import org.junit.jupiter.api.Test;
import software.ulpgc.chess.playerservice.architecture.model.Player;

import static org.junit.jupiter.api.Assertions.assertEquals;

public class RatingChangeTest {
    @Test
    void winBetweenEqualNewPlayersGivesTwenty() {
        assertEquals(20, new RatingChange(rated(800), rated(800), 1.0).value());
    }

    @Test
    void drawBetweenEqualPlayersGivesNothing() {
        assertEquals(0, new RatingChange(rated(800), rated(800), 0.5).value());
    }

    @Test
    void expectedWinGivesLittle() {
        assertEquals(10, new RatingChange(rated(1200), rated(1000), 1.0).value());
    }

    @Test
    void unexpectedLossTakesALot() {
        assertEquals(-30, new RatingChange(rated(1200), rated(1000), 0.0).value());
    }

    @Test
    void experiencedPlayerChangesHalfAsMuch() {
        assertEquals(10, new RatingChange(new Player("Magnus", 800, 800, 30, 0, 0), rated(800), 1.0).value());
    }

    private static Player rated(int rating) {
        return new Player("Magnus", rating, rating, 0, 0, 0);
    }
}
