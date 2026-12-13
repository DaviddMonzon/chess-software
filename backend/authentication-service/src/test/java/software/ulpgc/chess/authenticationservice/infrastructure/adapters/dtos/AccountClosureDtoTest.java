package software.ulpgc.chess.authenticationservice.infrastructure.adapters.dtos;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.function.Executable;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

public class AccountClosureDtoTest {
    @Test
    void givesThePassword() {
        assertEquals("torre alfil caballo", new AccountClosureDto("torre alfil caballo").requiredPassword());
    }

    @Test
    void missingPasswordIsRejected() {
        assertEquals("Missing password", messageOf(() -> new AccountClosureDto(null).requiredPassword()));
    }

    private static String messageOf(Executable executable) {
        return assertThrows(IllegalArgumentException.class, executable).getMessage();
    }
}
