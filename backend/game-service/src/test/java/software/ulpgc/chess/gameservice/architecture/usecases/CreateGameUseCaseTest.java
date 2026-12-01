package software.ulpgc.chess.gameservice.architecture.usecases;

import org.junit.jupiter.api.Test;
import software.ulpgc.chess.gameservice.architecture.model.Game;
import software.ulpgc.chess.gameservice.infrastructure.adapters.persistence.InMemoryGameStore;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;

public class CreateGameUseCaseTest {
    private final InMemoryGameStore store = new InMemoryGameStore();
    private final CreateGameUseCase createGame = new CreateGameUseCase(store);

    @Test
    void createdGameIsStoredWithoutMoves() {
        assertEquals(Optional.of(Game.initial()), store.load(createGame.execute()));
    }

    @Test
    void eachCreatedGameHasItsOwnId() {
        assertNotEquals(createGame.execute(), createGame.execute());
    }
}
