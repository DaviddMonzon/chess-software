package software.ulpgc.chess.webapp.architecture.usecases;

import org.junit.jupiter.api.Test;
import software.ulpgc.chess.webapp.architecture.model.Gender;
import software.ulpgc.chess.webapp.architecture.model.Player;
import software.ulpgc.chess.webapp.architecture.model.Profile;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;

class RetrieveRankingUseCaseTest {
    private final FakeBackend backend = new FakeBackend();
    private final RetrieveRankingUseCase useCase = new RetrieveRankingUseCase(backend.players());

    RetrieveRankingUseCaseTest() {
        backend.register("ana", new Profile("ana", "Ana", LocalDate.of(2001, 5, 2), Gender.Female, Optional.empty()), 1200);
    }

    @Test
    void leavesOutPlayersWithoutGames() {
        backend.players.put("luis", new Player("luis", 1300, 1300, 1, 0, 0, 1));
        assertEquals(List.of("luis"), useCase.execute().players().stream().map(Player::nickname).toList());
    }
}
