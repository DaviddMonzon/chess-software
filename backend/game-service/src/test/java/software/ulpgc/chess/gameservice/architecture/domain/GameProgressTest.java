package software.ulpgc.chess.gameservice.architecture.domain;

import org.junit.jupiter.api.Test;
import software.ulpgc.chess.gameservice.architecture.model.Game;
import software.ulpgc.chess.gameservice.architecture.model.Move;

import java.util.stream.IntStream;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static software.ulpgc.chess.gameservice.architecture.model.Color.Black;
import static software.ulpgc.chess.gameservice.architecture.model.Color.White;
import static software.ulpgc.chess.gameservice.architecture.model.GameStatus.*;

public class GameProgressTest {
    private final Game foolsMate = Game.initial()
            .with(Move.of("f2", "f3")).with(Move.of("e7", "e5"))
            .with(Move.of("g2", "g4")).with(Move.of("d8", "h4"));

    @Test
    void newGameIsOngoing() {
        assertEquals(Ongoing, new GameProgress(Game.initial()).status());
    }

    @Test
    void whiteResignationIsShown() {
        assertEquals(WhiteResigned, new GameProgress(Game.initial().resign(White)).status());
    }

    @Test
    void blackResignationIsShown() {
        assertEquals(BlackResigned, new GameProgress(Game.initial().with(Move.of("e2", "e4")).resign(Black)).status());
    }

    @Test
    void boardStatusIsShownWithoutResignation() {
        assertEquals(Checkmate, new GameProgress(foolsMate).status());
    }

    @Test
    void statusCanBeTakenFromAlreadyReplayedPositions() {
        assertEquals(Checkmate, new GameProgress(foolsMate, new GameReplay(foolsMate).positions().toList()).status());
    }

    @Test
    void fifthRepetitionOfAPositionIsADraw() {
        assertEquals(FivefoldRepetition, new GameProgress(knightsShuffled(4)).status());
    }

    @Test
    void fourthRepetitionOfAPositionIsNotADraw() {
        assertEquals(Ongoing, new GameProgress(knightsShuffled(3)).status());
    }

    @Test
    void repetitionDrawEndsTheGame() {
        assertTrue(new GameProgress(knightsShuffled(4)).isOver());
    }

    private static Game knightsShuffled(int times) {
        return IntStream.range(0, times).boxed().reduce(Game.initial(), (game, time) -> game
                .with(Move.of("g1", "f3")).with(Move.of("g8", "f6"))
                .with(Move.of("f3", "g1")).with(Move.of("f6", "g8")), (first, second) -> second);
    }

    @Test
    void ongoingGameIsNotOver() {
        assertFalse(new GameProgress(Game.initial()).isOver());
    }

    @Test
    void checkIsNotOver() {
        Game check = Game.initial().with(Move.of("e2", "e4")).with(Move.of("f7", "f6")).with(Move.of("d1", "h5"));
        assertFalse(new GameProgress(check).isOver());
    }

    @Test
    void checkmateIsOver() {
        assertTrue(new GameProgress(foolsMate).isOver());
    }

    @Test
    void resignedGameIsOver() {
        assertTrue(new GameProgress(Game.initial().resign(White)).isOver());
    }
}
