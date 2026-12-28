package software.ulpgc.chess.webapp.architecture.usecases;

import org.junit.jupiter.api.Test;
import software.ulpgc.chess.webapp.architecture.model.Gender;
import software.ulpgc.chess.webapp.architecture.model.Profile;

import java.time.LocalDate;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;

class RetrieveMatchUseCaseTest {
    private final FakeBackend backend = new FakeBackend();
    private final RetrieveMatchUseCase useCase = new RetrieveMatchUseCase(backend.matches());

    RetrieveMatchUseCaseTest() {
        backend.register("ana", new Profile("ana", "Ana", LocalDate.of(2001, 5, 2), Gender.Female, Optional.empty()), 1200);
    }

    @Test
    void findsAnExistingMatch() {
        String id = backend.matches().create("token-ana");
        assertEquals(id, useCase.execute(id).orElseThrow().id());
    }

    @Test
    void unknownMatchIsEmpty() {
        assertEquals(Optional.empty(), useCase.execute("nada"));
    }
}
