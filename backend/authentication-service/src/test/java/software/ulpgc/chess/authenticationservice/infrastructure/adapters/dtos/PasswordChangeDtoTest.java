package software.ulpgc.chess.authenticationservice.infrastructure.adapters.dtos;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.function.Executable;
import software.ulpgc.chess.authenticationservice.architecture.model.Password;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

public class PasswordChangeDtoTest {
    @Test
    void givesBothPasswords() {
        PasswordChangeDto change = new PasswordChangeDto("torre alfil caballo", "dama rey peon caballo");
        assertEquals("torre alfil caballo", change.requiredCurrentPassword());
        assertEquals(new Password("dama rey peon caballo"), change.toNewPassword());
    }

    @Test
    void missingCurrentPasswordIsRejected() {
        assertEquals("Missing currentPassword", messageOf(() -> new PasswordChangeDto(null, "dama rey peon caballo").requiredCurrentPassword()));
    }

    @Test
    void missingNewPasswordIsRejected() {
        assertEquals("Missing newPassword", messageOf(() -> new PasswordChangeDto("torre alfil caballo", null).toNewPassword()));
    }

    @Test
    void shortNewPasswordIsRejected() {
        assertEquals("Password must be 15 to 64 characters", messageOf(() -> new PasswordChangeDto("torre alfil caballo", "corta").toNewPassword()));
    }

    private static String messageOf(Executable executable) {
        return assertThrows(IllegalArgumentException.class, executable).getMessage();
    }
}
