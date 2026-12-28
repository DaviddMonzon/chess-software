package software.ulpgc.chess.webapp.architecture.usecases;

import org.junit.jupiter.api.Test;
import software.ulpgc.chess.webapp.architecture.model.Gender;
import software.ulpgc.chess.webapp.architecture.model.Profile;
import software.ulpgc.chess.webapp.architecture.model.Session;
import software.ulpgc.chess.webapp.architecture.ports.Refusal;
import software.ulpgc.chess.webapp.architecture.ports.RefusedException;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class CloseAccountUseCaseTest {
    private final FakeBackend backend = new FakeBackend();
    private final CloseAccountUseCase useCase = new CloseAccountUseCase(backend.authentication(), backend.users());
    private final Session session = new Session("token-ana", "ana");

    CloseAccountUseCaseTest() {
        backend.register("ana", new Profile("ana", "Ana", LocalDate.of(2001, 5, 2), Gender.Female, Optional.empty()), 1200);
    }

    @Test
    void deletesTheProfileBeforeClosingTheAccount() {
        useCase.execute(session, "una-clave-bastante-larga");
        assertEquals(List.of("delete profile ana", "close account ana"), backend.calls);
        assertTrue(backend.players.containsKey("ana"));
    }

    @Test
    void wrongPasswordKeepsEverything() {
        assertEquals(Refusal.InvalidCredentials, assertThrows(RefusedException.class, () -> useCase.execute(session, "otra")).refusal());
        assertTrue(backend.profiles.containsKey("ana"));
        assertEquals(List.of(), backend.calls);
    }

    @Test
    void retryAfterTheProfileWasDeletedStillClosesTheAccount() {
        backend.profiles.remove("ana");
        useCase.execute(session, "una-clave-bastante-larga");
        assertEquals(List.of("delete profile ana", "close account ana"), backend.calls);
    }
}
