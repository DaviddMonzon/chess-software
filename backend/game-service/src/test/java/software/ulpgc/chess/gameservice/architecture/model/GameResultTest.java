package software.ulpgc.chess.gameservice.architecture.model;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static software.ulpgc.chess.gameservice.architecture.model.Color.Black;
import static software.ulpgc.chess.gameservice.architecture.model.Color.White;
import static software.ulpgc.chess.gameservice.architecture.model.GameResult.*;

public class GameResultTest {
    @Test
    void checkmatedSideToMoveLoses() {
        assertEquals(BlackWins, GameResult.of(GameStatus.Checkmate, White));
        assertEquals(WhiteWins, GameResult.of(GameStatus.Checkmate, Black));
    }

    @Test
    void resigningSideLoses() {
        assertEquals(BlackWins, GameResult.of(GameStatus.WhiteResigned, White));
        assertEquals(WhiteWins, GameResult.of(GameStatus.BlackResigned, White));
    }

    @Test
    void stalemateIsADraw() {
        assertEquals(Draw, GameResult.of(GameStatus.Stalemate, Black));
    }

    @Test
    void insufficientMaterialIsADraw() {
        assertEquals(Draw, GameResult.of(GameStatus.InsufficientMaterial, White));
    }

    @Test
    void automaticDrawsAreDraws() {
        assertEquals(Draw, GameResult.of(GameStatus.FivefoldRepetition, White));
        assertEquals(Draw, GameResult.of(GameStatus.SeventyFiveMoveRule, Black));
    }

    @Test
    void gameInProgressIsUnfinished() {
        assertEquals(Unfinished, GameResult.of(GameStatus.Ongoing, White));
        assertEquals(Unfinished, GameResult.of(GameStatus.Check, Black));
    }
}
