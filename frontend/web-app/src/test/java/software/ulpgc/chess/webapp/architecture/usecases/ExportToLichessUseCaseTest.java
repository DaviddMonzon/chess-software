package software.ulpgc.chess.webapp.architecture.usecases;

import org.junit.jupiter.api.Test;
import software.ulpgc.chess.webapp.architecture.model.Gender;
import software.ulpgc.chess.webapp.architecture.model.Profile;

import java.time.LocalDate;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;

class ExportToLichessUseCaseTest {
    private final FakeBackend backend = new FakeBackend();
    private final ExportToLichessUseCase useCase = new ExportToLichessUseCase(backend.matches(), pgn -> "https://lichess.org/" + pgn.length());

    ExportToLichessUseCaseTest() {
        backend.register("ana", new Profile("ana", "Ana", LocalDate.of(2001, 5, 2), Gender.Female, Optional.empty()), 1200);
    }

    @Test
    void sendsThePgnOfTheMatchToLichess() {
        String pgn = backend.matches().scoresheetOf("a10c3e0");
        assertEquals("https://lichess.org/" + pgn.length(), useCase.execute(backend.matches().create("token-ana")));
    }
}
