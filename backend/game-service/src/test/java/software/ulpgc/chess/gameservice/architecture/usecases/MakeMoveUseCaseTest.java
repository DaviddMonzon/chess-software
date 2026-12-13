package software.ulpgc.chess.gameservice.architecture.usecases;

import org.junit.jupiter.api.Test;
import software.ulpgc.chess.gameservice.architecture.model.Game;
import software.ulpgc.chess.gameservice.architecture.model.Move;
import software.ulpgc.chess.gameservice.infrastructure.adapters.persistence.InMemoryGameStore;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static software.ulpgc.chess.gameservice.architecture.model.Color.Black;
import static software.ulpgc.chess.gameservice.architecture.model.GameStatus.Checkmate;
import static software.ulpgc.chess.gameservice.architecture.model.GameStatus.Ongoing;

public class MakeMoveUseCaseTest {
    private final InMemoryGameStore store = new InMemoryGameStore();
    private final String id = new CreateGameUseCase(store).execute();
    private final MakeMoveUseCase makeMove = new MakeMoveUseCase(store);

    @Test
    void legalMoveIsStoredInTheGame() {
        makeMove.execute(id, Move.of("e2", "e4"));
        assertEquals(Optional.of(Game.initial().with(Move.of("e2", "e4"))), store.load(id));
    }

    @Test
    void legalMoveReturnsTheStatusOfTheNewPosition() {
        assertEquals(Ongoing, makeMove.execute(id, Move.of("e2", "e4")));
    }

    @Test
    void illegalMoveIsRejectedAndNotStored() {
        assertThrows(IllegalMoveException.class, () -> makeMove.execute(id, Move.of("e2", "e5")));
        assertEquals(Optional.of(Game.initial()), store.load(id));
    }

    @Test
    void moveInAnUnknownGameIsRejected() {
        assertThrows(GameNotFoundException.class, () -> makeMove.execute("unknown", Move.of("e2", "e4")));
    }

    @Test
    void foolsMateEndsInCheckmate() {
        makeMove.execute(id, Move.of("f2", "f3"));
        makeMove.execute(id, Move.of("e7", "e5"));
        makeMove.execute(id, Move.of("g2", "g4"));
        assertEquals(Checkmate, makeMove.execute(id, Move.of("d8", "h4")));
    }

    @Test
    void moveInAResignedGameIsRejected() {
        new ResignGameUseCase(store).execute(id, Black);
        assertThrows(GameOverException.class, () -> makeMove.execute(id, Move.of("e2", "e4")));
    }

    @Test
    void moveAfterCheckmateIsRejected() {
        makeMove.execute(id, Move.of("f2", "f3"));
        makeMove.execute(id, Move.of("e7", "e5"));
        makeMove.execute(id, Move.of("g2", "g4"));
        makeMove.execute(id, Move.of("d8", "h4"));
        assertThrows(GameOverException.class, () -> makeMove.execute(id, Move.of("e2", "e4")));
    }
}
