package software.ulpgc.chess.webapp.infrastructure.adapters.pages;

import org.junit.jupiter.api.Test;
import software.ulpgc.chess.webapp.architecture.model.Outcome;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class OutcomeTextTest {
    @Test
    void finishedOutcomesHaveTheirWordAndColor() {
        assertEquals("Ganada", new OutcomeText(Outcome.Won).label());
        assertEquals("won", new OutcomeText(Outcome.Won).tone());
        assertEquals("Perdida", new OutcomeText(Outcome.Lost).label());
        assertEquals("Tablas", new OutcomeText(Outcome.Drawn).label());
        assertFalse(new OutcomeText(Outcome.Aborted).isLive());
    }

    @Test
    void unfinishedMatchesAreLive() {
        assertEquals("En curso", new OutcomeText(Outcome.Ongoing).label());
        assertTrue(new OutcomeText(Outcome.Waiting).isLive());
    }
}
