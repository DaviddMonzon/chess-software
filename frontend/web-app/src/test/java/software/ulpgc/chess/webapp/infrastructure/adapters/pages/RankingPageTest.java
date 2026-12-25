package software.ulpgc.chess.webapp.infrastructure.adapters.pages;

import org.junit.jupiter.api.Test;
import software.ulpgc.chess.webapp.architecture.model.Player;
import software.ulpgc.chess.webapp.architecture.model.Ranking;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class RankingPageTest {
    private static final Player CARLA = new Player("carla_v", 1702, 1710, 30, 5, 6, 41);
    private static final Player DAVID = new Player("david_ms", 1512, 1540, 7, 2, 5, 14);

    @Test
    void rowsAreNumberedAndYoursIsMarked() {
        RankingPage page = RankingPage.of(new Ranking(List.of(CARLA, DAVID)), PlayerPanel.of(DAVID));
        assertEquals(List.of(new RankingRow(1, "carla_v", 41, 1702, false), new RankingRow(2, "david_ms", 14, 1512, true)), page.rows());
        assertEquals(2, page.position());
    }

    @Test
    void playerWithoutGamesIsANewcomerWithoutPosition() {
        RankingPage page = RankingPage.of(new Ranking(List.of(CARLA)), PlayerPanel.unknown("nuevo"));
        assertEquals(0, page.position());
        assertTrue(page.newcomer());
    }
}
