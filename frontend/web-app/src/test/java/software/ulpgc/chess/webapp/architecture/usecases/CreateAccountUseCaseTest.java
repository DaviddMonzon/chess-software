package software.ulpgc.chess.webapp.architecture.usecases;

import org.junit.jupiter.api.Test;
import software.ulpgc.chess.webapp.architecture.model.Gender;
import software.ulpgc.chess.webapp.architecture.model.Profile;
import software.ulpgc.chess.webapp.architecture.model.Registration;
import software.ulpgc.chess.webapp.architecture.model.SkillLevel;
import software.ulpgc.chess.webapp.architecture.ports.Refusal;
import software.ulpgc.chess.webapp.architecture.ports.RefusedException;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;

class CreateAccountUseCaseTest {
    private static final String PASSWORD = "una-clave-bastante-larga";
    private final FakeBackend backend = new FakeBackend();
    private final CreateAccountUseCase useCase = new CreateAccountUseCase(backend.authentication(), backend.users());

    private static Registration registrationOf(String name) {
        return new Registration("david_ms", "david@correo.es", PASSWORD, new Profile("david_ms", name, LocalDate.of(2003, 3, 14), Gender.Male, Optional.empty()), SkillLevel.Intermediate);
    }

    @Test
    void createsTheAccountAndTheProfileAndReturnsASession() {
        String token = useCase.execute(registrationOf("David"));
        assertEquals("david_ms", backend.sessions.get(token));
        assertEquals(1200, backend.players.get("david_ms").rating());
        assertEquals(List.of("create account david_ms", "create profile david_ms"), backend.calls);
    }

    @Test
    void closesTheAccountWhenTheProfileIsRejected() {
        RefusedException refusal = assertThrows(RefusedException.class, () -> useCase.execute(registrationOf("Rechazado")));
        assertEquals(Refusal.MISSING_NAME, refusal.refusal());
        assertFalse(backend.passwords.containsKey("david_ms"));
        assertEquals(List.of("create account david_ms", "create profile david_ms", "close account david_ms"), backend.calls);
    }

    @Test
    void takenNicknameCreatesNothing() {
        backend.passwords.put("david_ms", PASSWORD);
        assertEquals(Refusal.ACCOUNT_EXISTS, assertThrows(RefusedException.class, () -> useCase.execute(registrationOf("David"))).refusal());
        assertEquals(List.of(), backend.calls);
    }
}
