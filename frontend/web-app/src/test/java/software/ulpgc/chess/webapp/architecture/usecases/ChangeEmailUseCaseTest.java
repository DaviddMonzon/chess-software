package software.ulpgc.chess.webapp.architecture.usecases;

import org.junit.jupiter.api.Test;
import software.ulpgc.chess.webapp.architecture.model.Gender;
import software.ulpgc.chess.webapp.architecture.model.Profile;
import software.ulpgc.chess.webapp.architecture.ports.Refusal;
import software.ulpgc.chess.webapp.architecture.ports.RefusedException;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class ChangeEmailUseCaseTest {
    private final FakeBackend backend = new FakeBackend();
    private final ChangeEmailUseCase useCase = new ChangeEmailUseCase(backend.authentication());

    ChangeEmailUseCaseTest() {
        backend.register("ana", new Profile("ana", "Ana", LocalDate.of(2001, 5, 2), Gender.Female, Optional.empty()), 1200);
    }

    @Test
    void changesTheEmailWithTheRightPassword() {
        useCase.execute("token-ana", "una-clave-bastante-larga", "ana@example.com");
        assertEquals(List.of("change email ana@example.com"), backend.calls);
    }

    @Test
    void wrongPasswordIsRefused() {
        assertEquals(Refusal.IncorrectPassword, assertThrows(RefusedException.class, () -> useCase.execute("token-ana", "otra", "ana@example.com")).refusal());
    }
}
