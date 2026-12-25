package software.ulpgc.chess.webapp.architecture.model;

import org.junit.jupiter.api.Test;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;

class MatchResultTest {
    @Test
    void onlyWinsHaveAWinner() {
        assertEquals(Optional.of(Color.White), MatchResult.WhiteWins.winner());
        assertEquals(Optional.of(Color.Black), MatchResult.BlackWins.winner());
        assertEquals(Optional.empty(), MatchResult.Draw.winner());
        assertEquals(Optional.empty(), MatchResult.Aborted.winner());
    }
}
