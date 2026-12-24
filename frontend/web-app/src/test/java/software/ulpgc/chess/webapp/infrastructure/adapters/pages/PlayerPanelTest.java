package software.ulpgc.chess.webapp.infrastructure.adapters.pages;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class PlayerPanelTest {
    @Test
    void oneIsWrittenInSingular() {
        assertEquals("1 partida · 0 ganadas · 0 tablas · 1 perdida", new PlayerPanel("ana", 1180, 1200, 1, 0, 0, 1).summary());
    }

    @Test
    void severalAreWrittenInPlural() {
        assertEquals("5 partidas · 3 ganadas · 1 tabla · 1 perdida", new PlayerPanel("ana", 1240, 1250, 5, 3, 1, 1).summary());
    }
}
