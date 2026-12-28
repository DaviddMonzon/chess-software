package software.ulpgc.chess.webapp.architecture.usecases;

import org.junit.jupiter.api.Test;
import software.ulpgc.chess.webapp.architecture.model.Gender;
import software.ulpgc.chess.webapp.architecture.model.Profile;

import java.time.LocalDate;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertTrue;

class ResignMatchUseCaseTest {
    private final FakeBackend backend = new FakeBackend();
    private final ResignMatchUseCase useCase = new ResignMatchUseCase(backend.matches());

    ResignMatchUseCaseTest() {
        backend.register("ana", new Profile("ana", "Ana", LocalDate.of(2001, 5, 2), Gender.Female, Optional.empty()), 1200);
    }

    @Test
    void finishesTheMatch() {
        String id = backend.matches().create("token-ana");
        useCase.execute("token-ana", id);
        assertTrue(backend.matches().byId(id).orElseThrow().isFinished());
    }
}
