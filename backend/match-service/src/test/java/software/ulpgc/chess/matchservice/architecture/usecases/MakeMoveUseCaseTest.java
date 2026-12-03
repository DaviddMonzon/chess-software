package software.ulpgc.chess.matchservice.architecture.usecases;

import org.junit.jupiter.api.Test;
import software.ulpgc.chess.matchservice.architecture.model.Color;
import software.ulpgc.chess.matchservice.architecture.model.Move;
import software.ulpgc.chess.matchservice.infrastructure.adapters.persistence.InMemoryMatchStore;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

public class MakeMoveUseCaseTest {
    private final InMemoryMatchStore store = new InMemoryMatchStore();
    private final FakeGameGateway gateway = new FakeGameGateway(Color.White);
    private final String id = new CreateMatchUseCase(store, gateway).execute("alice");
    private final MakeMoveUseCase makeMove = new MakeMoveUseCase(store, gateway);
    private final Move move = new Move("e2", "e4", Optional.empty());

    @Test
    void playerWithTheTurnMoves() {
        new JoinMatchUseCase(store).execute(id, "bob");
        assertEquals("Ongoing", makeMove.execute(id, "alice", move));
    }

    @Test
    void moveIsForwardedToTheGameOfTheMatch() {
        new JoinMatchUseCase(store).execute(id, "bob");
        makeMove.execute(id, "alice", move);
        assertEquals("g1", gateway.movedGameId());
        assertEquals(move, gateway.movedMove());
    }

    @Test
    void playerWithoutTheTurnCannotMove() {
        new JoinMatchUseCase(store).execute(id, "bob");
        assertThrows(IllegalArgumentException.class, () -> makeMove.execute(id, "bob", move));
    }

    @Test
    void outsiderCannotMove() {
        new JoinMatchUseCase(store).execute(id, "bob");
        assertThrows(IllegalArgumentException.class, () -> makeMove.execute(id, "carol", move));
    }

    @Test
    void cannotMoveWhileAwaitingOpponent() {
        assertThrows(IllegalStateException.class, () -> makeMove.execute(id, "alice", move));
    }

    @Test
    void unknownMatchIsNotFound() {
        assertThrows(MatchNotFoundException.class, () -> makeMove.execute("unknown", "alice", move));
    }
}
