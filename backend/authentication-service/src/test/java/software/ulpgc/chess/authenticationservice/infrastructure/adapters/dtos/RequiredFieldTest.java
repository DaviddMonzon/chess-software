package software.ulpgc.chess.authenticationservice.infrastructure.adapters.dtos;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static software.ulpgc.chess.authenticationservice.infrastructure.adapters.dtos.RequiredField.required;

public class RequiredFieldTest {
    @Test
    void presentValueIsReturned() {
        assertEquals("david_ms", required("david_ms", "nickname"));
    }

    @Test
    void missingValueNamesTheField() {
        assertEquals("Missing nickname", assertThrows(IllegalArgumentException.class, () -> required(null, "nickname")).getMessage());
    }
}
