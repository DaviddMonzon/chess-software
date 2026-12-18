package software.ulpgc.chess.gameservice.infrastructure.adapters.persistence;

import org.junit.jupiter.api.Test;
import software.ulpgc.chess.gameservice.architecture.model.Game;
import software.ulpgc.chess.gameservice.architecture.model.Move;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;

public class InMemoryGameStoreTest {
    private final InMemoryGameStore store = new InMemoryGameStore();

    @Test
    void savedGameIsLoaded() {
        Game game = Game.initial().with(Move.of("e2", "e4"));
        store.save("g1", game);
        assertEquals(Optional.of(game), store.load("g1"));
    }

    @Test
    void unknownGameIsNotLoaded() {
        assertEquals(Optional.empty(), store.load("unknown"));
    }

    @Test
    void savingAgainReplacesTheGame() {
        store.save("g1", Game.initial());
        Game moved = Game.initial().with(Move.of("e2", "e4"));
        store.save("g1", moved);
        assertEquals(Optional.of(moved), store.load("g1"));
    }
}
