package software.ulpgc.chess.gameservice.architecture.usecases;

import org.junit.jupiter.api.Test;
import software.ulpgc.chess.gameservice.architecture.model.Game;
import software.ulpgc.chess.gameservice.architecture.model.Move;
import software.ulpgc.chess.gameservice.infrastructure.adapters.persistence.InMemoryGameStore;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static software.ulpgc.chess.gameservice.architecture.model.Color.Black;
import static software.ulpgc.chess.gameservice.architecture.model.Color.White;
import static software.ulpgc.chess.gameservice.architecture.model.GameStatus.BlackResigned;
import static software.ulpgc.chess.gameservice.architecture.model.GameStatus.WhiteResigned;

public class ResignGameUseCaseTest {
    private final InMemoryGameStore store = new InMemoryGameStore();
    private final String id = new CreateGameUseCase(store).execute();
    private final MakeMoveUseCase makeMove = new MakeMoveUseCase(store);
    private final ResignGameUseCase resignGame = new ResignGameUseCase(store);

    @Test
    void resignationReturnsTheResignedStatus() {
        assertEquals(WhiteResigned, resignGame.execute(id, White));
    }

    @Test
    void resignationIsStoredInTheGame() {
        makeMove.execute(id, Move.of("e2", "e4"));
        resignGame.execute(id, Black);
        assertEquals(Optional.of(Game.initial().with(Move.of("e2", "e4")).resign(Black)), store.load(id));
    }

    @Test
    void playerCanResignWhenItIsNotTheirTurn() {
        assertEquals(BlackResigned, resignGame.execute(id, Black));
    }

    @Test
    void resignedGameCannotBeResignedAgain() {
        resignGame.execute(id, Black);
        assertThrows(GameOverException.class, () -> resignGame.execute(id, White));
    }

    @Test
    void checkmatedGameCannotBeResigned() {
        makeMove.execute(id, Move.of("f2", "f3"));
        makeMove.execute(id, Move.of("e7", "e5"));
        makeMove.execute(id, Move.of("g2", "g4"));
        makeMove.execute(id, Move.of("d8", "h4"));
        assertThrows(GameOverException.class, () -> resignGame.execute(id, White));
    }

    @Test
    void unknownGameIsRejected() {
        assertThrows(GameNotFoundException.class, () -> resignGame.execute("unknown", White));
    }
}
