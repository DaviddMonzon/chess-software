package software.ulpgc.chess.gameservice.infrastructure.adapters.dtos;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static software.ulpgc.chess.gameservice.architecture.model.Color.Black;
import static software.ulpgc.chess.gameservice.architecture.model.Color.White;

public class ResignationDtoTest {
    @Test
    void whiteIsConverted() {
        assertEquals(White, new ResignationDto("White").toColor());
    }

    @Test
    void blackIsConverted() {
        assertEquals(Black, new ResignationDto("Black").toColor());
    }

    @Test
    void missingColorIsRejected() {
        assertEquals("Missing color", assertThrows(IllegalArgumentException.class, () -> new ResignationDto(null).toColor()).getMessage());
    }

    @Test
    void unknownColorIsRejected() {
        assertEquals("Invalid color: Red", assertThrows(IllegalArgumentException.class, () -> new ResignationDto("Red").toColor()).getMessage());
    }
}
