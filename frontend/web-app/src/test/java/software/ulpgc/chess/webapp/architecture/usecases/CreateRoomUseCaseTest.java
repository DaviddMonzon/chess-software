package software.ulpgc.chess.webapp.architecture.usecases;

import org.junit.jupiter.api.Test;
import software.ulpgc.chess.webapp.architecture.model.Gender;
import software.ulpgc.chess.webapp.architecture.model.Profile;

import java.time.LocalDate;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class CreateRoomUseCaseTest {
    private final FakeBackend backend = new FakeBackend();
    private final CreateRoomUseCase useCase = new CreateRoomUseCase(backend.matches());

    CreateRoomUseCaseTest() {
        backend.register("ana", new Profile("ana", "Ana", LocalDate.of(2001, 5, 2), Gender.Female, Optional.empty()), 1200);
    }

    @Test
    void creatorWaitsWithWhite() {
        String id = useCase.execute("token-ana");
        assertEquals("ana", backend.matches().byId(id).orElseThrow().white());
        assertTrue(backend.matches().byId(id).orElseThrow().isWaiting());
    }
}
