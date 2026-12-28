package software.ulpgc.chess.webapp.architecture.usecases;

import org.junit.jupiter.api.Test;
import software.ulpgc.chess.webapp.architecture.model.Gender;
import software.ulpgc.chess.webapp.architecture.model.Profile;
import software.ulpgc.chess.webapp.architecture.ports.Refusal;
import software.ulpgc.chess.webapp.architecture.ports.RefusedException;

import java.time.LocalDate;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class LogInUseCaseTest {
    private final FakeBackend backend = new FakeBackend();
    private final LogInUseCase useCase = new LogInUseCase(backend.authentication());

    LogInUseCaseTest() {
        backend.register("ana", new Profile("ana", "Ana", LocalDate.of(2001, 5, 2), Gender.Female, Optional.empty()), 1200);
    }

    @Test
    void rightPasswordOpensASession() {
        assertEquals(Optional.of("ana"), backend.authentication().nicknameOf(useCase.execute("ana", "una-clave-bastante-larga")));
    }

    @Test
    void wrongPasswordIsRefused() {
        assertEquals(Refusal.InvalidCredentials, assertThrows(RefusedException.class, () -> useCase.execute("ana", "otra")).refusal());
    }
}
