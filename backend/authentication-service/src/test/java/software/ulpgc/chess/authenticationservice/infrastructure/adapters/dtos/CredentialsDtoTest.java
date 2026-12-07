package software.ulpgc.chess.authenticationservice.infrastructure.adapters.dtos;

import com.google.gson.Gson;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

public class CredentialsDtoTest {
    @Test
    void readsTheJsonFields() {
        CredentialsDto credentials = new Gson().fromJson("{\"login\":\"pat@correos.es\",\"password\":\"corta\"}", CredentialsDto.class);
        assertEquals("pat@correos.es", credentials.requiredLogin());
        assertEquals("corta", credentials.requiredPassword());
    }

    @Test
    void missingLoginIsRejected() {
        assertEquals("Missing login", assertThrows(IllegalArgumentException.class, new CredentialsDto(null, "corta")::requiredLogin).getMessage());
    }

    @Test
    void missingPasswordIsRejected() {
        assertEquals("Missing password", assertThrows(IllegalArgumentException.class, new CredentialsDto("PatElCartero", null)::requiredPassword).getMessage());
    }
}
