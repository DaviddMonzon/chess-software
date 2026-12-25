package software.ulpgc.chess.webapp.architecture.model;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

class ScoresheetTest {
    @Test
    void keepsOnlyTheMovesOfTheMovetext() {
        String pgn = "[Event \"Casual game\"]\n[White \"david_ms\"]\n\n1. e4 e5 2. Bc4 Nc6 3. Qh5 Nf6 4. Qxf7# 1-0\n";
        assertEquals(List.of("e4", "e5", "Bc4", "Nc6", "Qh5", "Nf6", "Qxf7#"), new Scoresheet(pgn).sanMoves());
    }

    @Test
    void longMovetextSplitInLinesIsJoined() {
        assertEquals(List.of("O-O", "O-O-O", "hxg8=Q"), new Scoresheet("[Result \"*\"]\n\n10. O-O O-O-O\n11. hxg8=Q *").sanMoves());
    }

    @Test
    void drawMarkerIsNotAMove() {
        assertEquals(List.of("Kh1"), new Scoresheet("1. Kh1 1/2-1/2").sanMoves());
    }

    @Test
    void emptyScoresheetHasNoMoves() {
        assertEquals(List.of(), new Scoresheet("").sanMoves());
    }
}
