package software.ulpgc.chess.authenticationservice.infrastructure.adapters.dtos;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.function.Executable;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

public class EmailChangeDtoTest {
    @Test
    void givesPasswordAndEmail() {
        EmailChangeDto change = new EmailChangeDto("torre alfil caballo", "pat@gmail.com");
        assertEquals("torre alfil caballo", change.requiredPassword());
        assertEquals("pat@gmail.com", change.requiredEmail());
    }

    @Test
    void missingPasswordIsRejected() {
        assertEquals("Missing password", messageOf(() -> new EmailChangeDto(null, "pat@gmail.com").requiredPassword()));
    }

    @Test
    void missingEmailIsRejected() {
        assertEquals("Missing email", messageOf(() -> new EmailChangeDto("torre alfil caballo", null).requiredEmail()));
    }

    private static String messageOf(Executable executable) {
        return assertThrows(IllegalArgumentException.class, executable).getMessage();
    }
}
