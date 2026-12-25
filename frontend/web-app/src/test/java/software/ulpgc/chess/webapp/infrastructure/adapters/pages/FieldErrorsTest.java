package software.ulpgc.chess.webapp.infrastructure.adapters.pages;

import org.junit.jupiter.api.Test;
import software.ulpgc.chess.webapp.architecture.ports.Refusal;
import software.ulpgc.chess.webapp.architecture.ports.RefusedException;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class FieldErrorsTest {
    @Test
    void wrongConfirmationPasswordIsShownOnThePasswordField() {
        assertEquals(Map.of("password", "La contraseña no es correcta."), FieldErrors.attempt(() -> {
            throw new RefusedException(Refusal.INVALID_CREDENTIALS, "Invalid credentials");
        }));
    }

    @Test
    void takenNicknameIsShownOnTheNicknameField() {
        assertEquals(Map.of("nickname", "Ese nickname ya está cogido."), FieldErrors.attempt(() -> {
            throw new RefusedException(Refusal.ACCOUNT_EXISTS, "Account already exists: ana");
        }));
    }

    @Test
    void refusalsWithoutFieldGoUp() {
        assertThrows(RefusedException.class, () -> FieldErrors.attempt(() -> {
            throw new RefusedException(Refusal.NOT_YOUR_TURN, "Not your turn");
        }));
    }

    @Test
    void successHasNoErrors() {
        assertEquals(Map.of(), FieldErrors.attempt(() -> {
        }));
    }
}
