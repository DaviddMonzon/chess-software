package software.ulpgc.chess.gameservice.infrastructure.adapters.pgn;

import org.junit.jupiter.api.Test;
import software.ulpgc.chess.gameservice.architecture.model.Color;
import software.ulpgc.chess.gameservice.architecture.model.GameStatus;
import software.ulpgc.chess.gameservice.architecture.model.notation.Scoresheet;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static software.ulpgc.chess.gameservice.architecture.model.Color.Black;
import static software.ulpgc.chess.gameservice.architecture.model.Color.White;
import static software.ulpgc.chess.gameservice.architecture.model.GameStatus.*;

public class PgnGameTerminationMarkerTest {
    @Test
    void whiteWinsWhenBlackIsCheckmated() {
        assertEquals("1-0", marker(Black, Checkmate));
    }

    @Test
    void blackWinsWhenWhiteIsCheckmated() {
        assertEquals("0-1", marker(White, Checkmate));
    }

    @Test
    void resignationGivesTheWinToTheOpponent() {
        assertEquals("0-1", marker(White, WhiteResigned));
        assertEquals("1-0", marker(White, BlackResigned));
    }

    @Test
    void stalemateIsADraw() {
        assertEquals("1/2-1/2", marker(Black, Stalemate));
    }

    @Test
    void unfinishedGameIsMarkedWithAsterisk() {
        assertEquals("*", marker(White, Ongoing));
        assertEquals("*", marker(Black, Check));
    }

    private static String marker(Color turn, GameStatus status) {
        return new PgnGameTerminationMarker(Scoresheet.of(List.of(), turn, status)).text();
    }
}
