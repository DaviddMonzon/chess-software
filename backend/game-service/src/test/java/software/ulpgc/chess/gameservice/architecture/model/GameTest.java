package software.ulpgc.chess.gameservice.architecture.model;

import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static software.ulpgc.chess.gameservice.architecture.model.Color.Black;

public class GameTest {
    private final Game game = Game.initial();

    @Test
    void initialHasNoMoves() {
        assertEquals(List.of(), game.moves());
    }

    @Test
    void initialIsNotResigned() {
        assertEquals(Optional.empty(), game.resignedBy());
    }

    @Test
    void withAddsTheMoveAtTheEnd() {
        assertEquals(List.of(Move.of("e2", "e4"), Move.of("e7", "e5")),
                game.with(Move.of("e2", "e4")).with(Move.of("e7", "e5")).moves());
    }

    @Test
    void withDoesNotChangeTheOriginalGame() {
        game.with(Move.of("e2", "e4"));
        assertEquals(List.of(), game.moves());
    }

    @Test
    void movesCannotBeModified() {
        assertThrows(UnsupportedOperationException.class, () -> game.with(Move.of("e2", "e4")).moves().clear());
    }

    @Test
    void resignRecordsTheColorThatResigned() {
        assertEquals(Optional.of(Black), game.with(Move.of("e2", "e4")).resign(Black).resignedBy());
    }

    @Test
    void resignKeepsTheMoves() {
        assertEquals(List.of(Move.of("e2", "e4")), game.with(Move.of("e2", "e4")).resign(Black).moves());
    }

    @Test
    void resignDoesNotChangeTheOriginalGame() {
        game.resign(Black);
        assertEquals(Optional.empty(), game.resignedBy());
    }
}
