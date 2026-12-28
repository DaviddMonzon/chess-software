package software.ulpgc.chess.webapp.architecture.usecases;

import org.junit.jupiter.api.Test;
import software.ulpgc.chess.webapp.architecture.model.Gender;
import software.ulpgc.chess.webapp.architecture.model.Profile;

import java.time.LocalDate;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;

class RetrievePositionsUseCaseTest {
    private final FakeBackend backend = new FakeBackend();
    private final RetrievePositionsUseCase useCase = new RetrievePositionsUseCase(backend.matches(), backend.games());

    RetrievePositionsUseCaseTest() {
        backend.register("ana", new Profile("ana", "Ana", LocalDate.of(2001, 5, 2), Gender.Female, Optional.empty()), 1200);
    }

    @Test
    void returnsOnePositionPerMoveAndTheInitialOne() {
        assertEquals(2, useCase.execute(backend.matches().create("token-ana")).orElseThrow().size());
    }

    @Test
    void unknownMatchHasNoPositions() {
        assertEquals(Optional.empty(), useCase.execute("nada"));
    }
}
