package software.ulpgc.chess.webapp.infrastructure.adapters.pages;

import org.junit.jupiter.api.Test;
import software.ulpgc.chess.webapp.architecture.model.Color;
import software.ulpgc.chess.webapp.architecture.model.Game;
import software.ulpgc.chess.webapp.architecture.model.GameStatus;
import software.ulpgc.chess.webapp.architecture.model.Match;
import software.ulpgc.chess.webapp.architecture.model.MatchResult;
import software.ulpgc.chess.webapp.architecture.model.MatchState;
import software.ulpgc.chess.webapp.architecture.model.Move;

import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

class MatchStateJsonTest {
    private static final Move E4 = new Move("e2", "e4", Optional.empty());
    private static final Move E5 = new Move("e7", "e5", Optional.empty());
    private static final Game GAME = new Game(List.of(E4), Map.of("e4", "WhitePawn"), Color.Black, GameStatus.Ongoing, List.of(E5));

    private static MatchState stateWith(Optional<MatchResult> result) {
        return new MatchState(new Match("m1", "g1", "david_ms", Optional.of("ana_tablero"), Instant.EPOCH, result), GAME, List.of("e4"));
    }

    @Test
    void onlyThePlayerWithTheTurnReceivesTheLegalMoves() {
        assertEquals(List.of(new MatchStateJson.MoveView("e7", "e5", null)), MatchStateJson.of(stateWith(Optional.empty()), Optional.of(Color.Black), null).legalMoves());
        assertEquals(List.of(), MatchStateJson.of(stateWith(Optional.empty()), Optional.of(Color.White), null).legalMoves());
        assertEquals(List.of(), MatchStateJson.of(stateWith(Optional.empty()), Optional.empty(), null).legalMoves());
    }

    @Test
    void lastMoveAndMovesAreSent() {
        MatchStateJson json = MatchStateJson.of(stateWith(Optional.empty()), Optional.of(Color.White), null);
        assertEquals(new MatchStateJson.MoveView("e2", "e4", null), json.lastMove());
        assertEquals(List.of("e4"), json.moves());
        assertNull(json.ending());
    }

    @Test
    void finishedMatchHasNoLegalMovesAndAnEnding() {
        MatchStateJson json = MatchStateJson.of(stateWith(Optional.of(MatchResult.Aborted)), Optional.of(Color.Black), Map.of("david_ms", 1500));
        assertEquals(List.of(), json.legalMoves());
        assertEquals("Partida abortada", json.ending().title());
        assertEquals(Map.of("david_ms", 1500), json.ratings());
    }
}
