package software.ulpgc.chess.webapp.architecture.usecases;

import org.junit.jupiter.api.Test;
import software.ulpgc.chess.webapp.architecture.model.Gender;
import software.ulpgc.chess.webapp.architecture.model.Profile;

import java.time.LocalDate;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;

class RetrievePlayerUseCaseTest {
    private final FakeBackend backend = new FakeBackend();
    private final RetrievePlayerUseCase useCase = new RetrievePlayerUseCase(backend.players());

    RetrievePlayerUseCaseTest() {
        backend.register("ana", new Profile("ana", "Ana", LocalDate.of(2001, 5, 2), Gender.Female, Optional.empty()), 1200);
    }

    @Test
    void returnsTheRatingOfThePlayer() {
        assertEquals(1200, useCase.execute("ana").orElseThrow().rating());
    }

    @Test
    void unknownPlayerIsEmpty() {
        assertEquals(Optional.empty(), useCase.execute("nadie"));
    }
}
