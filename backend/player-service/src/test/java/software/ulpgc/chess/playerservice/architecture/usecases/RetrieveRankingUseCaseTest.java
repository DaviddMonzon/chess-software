package software.ulpgc.chess.playerservice.architecture.usecases;

import org.junit.jupiter.api.Test;
import software.ulpgc.chess.playerservice.architecture.model.Player;
import software.ulpgc.chess.playerservice.architecture.model.SkillLevel;
import software.ulpgc.chess.playerservice.infrastructure.adapters.persistence.InMemoryPlayerStore;

import java.util.List;
import java.util.stream.IntStream;

import static org.junit.jupiter.api.Assertions.assertEquals;

public class RetrieveRankingUseCaseTest {
    private final InMemoryPlayerStore store = new InMemoryPlayerStore();
    private final RetrieveRankingUseCase retrieveRanking = new RetrieveRankingUseCase(store);

    @Test
    void playersAreSortedByRatingFromHighestToLowest() {
        Player hikaru = new Player("Hikaru", 1190, 1200, 2, 2, 2);
        Player magnus = new Player("Magnus", 1210, 1250, 3, 2, 1);
        store.save(hikaru);
        store.save(magnus);
        assertEquals(List.of(magnus, hikaru), retrieveRanking.execute());
    }

    @Test
    void playersWithTheSameRatingAreSortedByNickname() {
        Player hikaru = new Player("hikaru", 1200, 1200, 1, 0, 0);
        Player alireza = new Player("Alireza", 1200, 1200, 0, 1, 0);
        store.save(hikaru);
        store.save(alireza);
        assertEquals(List.of(alireza, hikaru), retrieveRanking.execute());
    }

    @Test
    void playersWithoutGamesAreLeftOut() {
        store.save(Player.of("Magnus", SkillLevel.Advanced));
        assertEquals(List.of(), retrieveRanking.execute());
    }

    @Test
    void rankingShowsTheTopHundred() {
        IntStream.range(0, 101).forEach(index -> store.save(new Player("player" + index, 1000 + index, 1000 + index, 1, 0, 0)));
        assertEquals(100, retrieveRanking.execute().size());
        assertEquals("player100", retrieveRanking.execute().getFirst().nickname());
    }
}
