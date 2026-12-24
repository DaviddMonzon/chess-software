package software.ulpgc.chess.webapp.infrastructure.adapters.pages;

import org.junit.jupiter.api.Test;
import software.ulpgc.chess.webapp.architecture.model.Color;
import software.ulpgc.chess.webapp.architecture.model.GameStatus;
import software.ulpgc.chess.webapp.architecture.model.MatchResult;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;

class EndingTextTest {
    @Test
    void winnerSeesVictoryAndLoserSeesDefeat() {
        assertEquals("Victoria por jaque mate", new EndingText(MatchResult.WhiteWins, GameStatus.Checkmate, Optional.of(Color.White)).summary());
        assertEquals("Derrota por jaque mate", new EndingText(MatchResult.WhiteWins, GameStatus.Checkmate, Optional.of(Color.Black)).summary());
        assertEquals("Has perdido", new EndingText(MatchResult.BlackWins, GameStatus.WhiteResigned, Optional.of(Color.White)).title());
    }

    @Test
    void reasonStartsWithACapital() {
        assertEquals("Rendición", new EndingText(MatchResult.BlackWins, GameStatus.WhiteResigned, Optional.of(Color.White)).reason());
        assertEquals("Jaque mate", new EndingText(MatchResult.BlackWins, GameStatus.Checkmate, Optional.empty()).reason());
    }

    @Test
    void automaticDrawsSayWhy() {
        assertEquals("Tablas por ahogado", new EndingText(MatchResult.Draw, GameStatus.Stalemate, Optional.of(Color.White)).summary());
        assertEquals("Tablas por la regla de las 75 jugadas", new EndingText(MatchResult.Draw, GameStatus.SeventyFiveMoveRule, Optional.empty()).summary());
        assertEquals("Tablas", new EndingText(MatchResult.Draw, GameStatus.FivefoldRepetition, Optional.of(Color.Black)).title());
    }

    @Test
    void abortedMatchHasNoWinner() {
        EndingText text = new EndingText(MatchResult.Aborted, GameStatus.Ongoing, Optional.of(Color.White));
        assertEquals("Partida abortada", text.title());
        assertEquals("Abortada", text.summary());
    }

    @Test
    void spectatorSeesTheWinningColor() {
        assertEquals("Ganan negras", new EndingText(MatchResult.BlackWins, GameStatus.Checkmate, Optional.empty()).title());
        assertEquals("Victoria de blancas por rendición", new EndingText(MatchResult.WhiteWins, GameStatus.BlackResigned, Optional.empty()).summary());
    }
}
