package software.ulpgc.chess.authenticationservice.infrastructure.adapters.dtos;

import com.google.gson.Gson;
import org.junit.jupiter.api.Test;
import software.ulpgc.chess.authenticationservice.architecture.model.Password;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

public class AccountDtoTest {
    private final AccountDto pat = new Gson().fromJson("{\"nickname\":\"PatElCartero\",\"email\":\"pat@correos.es\",\"password\":\"torre alfil caballo\"}", AccountDto.class);

    @Test
    void readsTheJsonFields() {
        assertEquals("PatElCartero", pat.requiredNickname());
        assertEquals("pat@correos.es", pat.requiredEmail());
        assertEquals(new Password("torre alfil caballo"), pat.toPassword());
    }

    @Test
    void missingNicknameIsRejected() {
        assertEquals("Missing nickname", assertThrows(IllegalArgumentException.class, new AccountDto(null, "pat@correos.es", "torre alfil caballo")::requiredNickname).getMessage());
    }

    @Test
    void missingEmailIsRejected() {
        assertEquals("Missing email", assertThrows(IllegalArgumentException.class, new AccountDto("PatElCartero", null, "torre alfil caballo")::requiredEmail).getMessage());
    }

    @Test
    void missingPasswordIsRejected() {
        assertEquals("Missing password", assertThrows(IllegalArgumentException.class, new AccountDto("PatElCartero", "pat@correos.es", null)::toPassword).getMessage());
    }

    @Test
    void shortPasswordIsRejected() {
        assertThrows(IllegalArgumentException.class, new AccountDto("PatElCartero", "pat@correos.es", "corta")::toPassword);
    }
}
