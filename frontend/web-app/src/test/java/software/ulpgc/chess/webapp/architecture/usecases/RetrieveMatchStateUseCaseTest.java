package software.ulpgc.chess.webapp.architecture.usecases;

import org.junit.jupiter.api.Test;
import software.ulpgc.chess.webapp.architecture.model.Gender;
import software.ulpgc.chess.webapp.architecture.model.Move;
import software.ulpgc.chess.webapp.architecture.model.Profile;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class RetrieveMatchStateUseCaseTest {
    private final FakeBackend backend = new FakeBackend();
    private final RetrieveMatchStateUseCase useCase = new RetrieveMatchStateUseCase(backend.matches(), backend.games());
    private final String id;

    RetrieveMatchStateUseCaseTest() {
        backend.register("ana", new Profile("ana", "Ana", LocalDate.of(2001, 5, 2), Gender.Female, Optional.empty()), 1487);
        id = backend.matches().create("token-ana");
    }

    @Test
    void newGameHasNoMovesInTheScoresheet() {
        assertEquals(List.of(), useCase.execute(id).orElseThrow().sanMoves());
    }

    @Test
    void movesComeInAlgebraicNotationFromTheScoresheet() {
        backend.games.put("game-" + id, FakeBackend.initialGame(List.of(new Move("e2", "e4", Optional.empty()))));
        assertEquals(List.of("e4"), useCase.execute(id).orElseThrow().sanMoves());
    }

    @Test
    void unknownMatchIsEmpty() {
        assertTrue(useCase.execute("unknown").isEmpty());
    }
}
