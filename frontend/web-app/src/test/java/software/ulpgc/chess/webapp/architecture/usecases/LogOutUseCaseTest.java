package software.ulpgc.chess.webapp.architecture.usecases;

import org.junit.jupiter.api.Test;
import software.ulpgc.chess.webapp.architecture.model.Gender;
import software.ulpgc.chess.webapp.architecture.model.Profile;

import java.time.LocalDate;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;

class LogOutUseCaseTest {
    private final FakeBackend backend = new FakeBackend();
    private final LogOutUseCase useCase = new LogOutUseCase(backend.authentication());

    LogOutUseCaseTest() {
        backend.register("ana", new Profile("ana", "Ana", LocalDate.of(2001, 5, 2), Gender.Female, Optional.empty()), 1200);
    }

    @Test
    void closesTheSession() {
        useCase.execute("token-ana");
        assertEquals(Optional.empty(), backend.authentication().nicknameOf("token-ana"));
    }
}
