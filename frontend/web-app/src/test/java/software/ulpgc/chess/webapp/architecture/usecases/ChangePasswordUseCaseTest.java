package software.ulpgc.chess.webapp.architecture.usecases;

import org.junit.jupiter.api.Test;
import software.ulpgc.chess.webapp.architecture.model.Gender;
import software.ulpgc.chess.webapp.architecture.model.Profile;
import software.ulpgc.chess.webapp.architecture.model.Session;
import software.ulpgc.chess.webapp.architecture.ports.RefusedException;

import java.time.LocalDate;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class ChangePasswordUseCaseTest {
    private final FakeBackend backend = new FakeBackend();
    private final ChangePasswordUseCase useCase = new ChangePasswordUseCase(backend.authentication());

    ChangePasswordUseCaseTest() {
        backend.register("ana", new Profile("ana", "Ana", LocalDate.of(2001, 5, 2), Gender.Female, Optional.empty()), 1200);
    }

    @Test
    void returnsASessionOpenedWithTheNewPassword() {
        String token = useCase.execute(new Session("token-ana", "ana"), "una-clave-bastante-larga", "otra-clave-bastante-larga");
        assertEquals(Optional.of("ana"), backend.authentication().nicknameOf(token));
        assertEquals("otra-clave-bastante-larga", backend.passwords.get("ana"));
    }

    @Test
    void wrongPasswordKeepsTheOldOne() {
        assertThrows(RefusedException.class, () -> useCase.execute(new Session("token-ana", "ana"), "otra", "otra-clave-bastante-larga"));
        assertEquals("una-clave-bastante-larga", backend.passwords.get("ana"));
    }
}
