package software.ulpgc.chess.webapp.infrastructure.adapters.pages;

import org.junit.jupiter.api.Test;
import software.ulpgc.chess.webapp.architecture.ports.Refusal;

import java.util.Arrays;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class RefusalTextTest {
    @Test
    void everyRefusalHasItsOwnText() {
        assertTrue(Arrays.stream(Refusal.values()).noneMatch(refusal -> RefusalText.of(refusal).equals("No se ha podido completar.")));
    }

    @Test
    void matchRefusalsAreExplained() {
        assertEquals("Todavía no tienes rival.", RefusalText.of(Refusal.AWAITING_OPPONENT));
        assertEquals("No juegas en esta partida.", RefusalText.of(Refusal.NOT_A_PLAYER));
    }
}
