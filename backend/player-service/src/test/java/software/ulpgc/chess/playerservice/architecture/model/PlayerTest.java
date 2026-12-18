package software.ulpgc.chess.playerservice.architecture.model;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

public class PlayerTest {
    @Test
    void newPlayerStartsWithTheRatingOfItsSkillLevel() {
        assertEquals(new Player("Magnus", 1200, 1200, 0, 0, 0), Player.of("Magnus", SkillLevel.Intermediate));
    }

    @Test
    void gamesPlayedIsTheSumOfWinsDrawsAndLosses() {
        assertEquals(6, new Player("Magnus", 800, 800, 3, 2, 1).gamesPlayed());
    }

    @Test
    void winAddsRatingWinAndPeakRating() {
        assertEquals(new Player("Magnus", 820, 820, 1, 0, 0), Player.of("Magnus", SkillLevel.Beginner).after(1.0, 20));
    }

    @Test
    void drawAddsADraw() {
        assertEquals(new Player("Magnus", 800, 800, 0, 1, 0), Player.of("Magnus", SkillLevel.Beginner).after(0.5, 0));
    }

    @Test
    void lossKeepsThePeakRating() {
        assertEquals(new Player("Magnus", 780, 800, 0, 0, 1), Player.of("Magnus", SkillLevel.Beginner).after(0.0, -20));
    }

    @Test
    void ratingNeverDropsBelowTheMinimum() {
        assertEquals(new Player("Magnus", 100, 400, 0, 0, 1), new Player("Magnus", 110, 400, 0, 0, 0).after(0.0, -40));
    }

    @Test
    void reservedNicknameCurrentIsRejected() {
        assertThrows(IllegalArgumentException.class, () -> Player.of("current", SkillLevel.Beginner));
    }

    @Test
    void scoreOtherThanWinDrawOrLossIsRejected() {
        assertThrows(IllegalArgumentException.class, () -> Player.of("Magnus", SkillLevel.Beginner).after(0.7, 10));
    }

    @Test
    void ratingBelowTheMinimumIsRejected() {
        assertThrows(IllegalArgumentException.class, () -> new Player("Magnus", 99, 400, 0, 0, 0));
    }

    @Test
    void peakRatingBelowRatingIsRejected() {
        assertThrows(IllegalArgumentException.class, () -> new Player("Magnus", 800, 799, 0, 0, 0));
    }

    @Test
    void negativeGameCountIsRejected() {
        assertThrows(IllegalArgumentException.class, () -> new Player("Magnus", 800, 800, -1, 0, 0));
    }

    @Test
    void invalidNicknameIsRejected() {
        assertThrows(IllegalArgumentException.class, () -> Player.of("12345", SkillLevel.Beginner));
    }
}
