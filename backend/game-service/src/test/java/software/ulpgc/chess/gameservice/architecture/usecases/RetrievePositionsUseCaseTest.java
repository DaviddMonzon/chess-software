package software.ulpgc.chess.gameservice.architecture.usecases;

import org.junit.jupiter.api.Test;
import software.ulpgc.chess.gameservice.architecture.model.Move;
import software.ulpgc.chess.gameservice.architecture.model.Position;
import software.ulpgc.chess.gameservice.architecture.model.Square;
import software.ulpgc.chess.gameservice.infrastructure.adapters.persistence.InMemoryGameStore;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static software.ulpgc.chess.gameservice.architecture.model.Piece.WhitePawn;

public class RetrievePositionsUseCaseTest {
    private final InMemoryGameStore store = new InMemoryGameStore();
    private final String id = new CreateGameUseCase(store).execute();
    private final RetrievePositionsUseCase retrievePositions = new RetrievePositionsUseCase(store);

    @Test
    void newGameHasOnlyTheInitialPosition() {
        assertEquals(List.of(Position.initial()), retrievePositions.execute(id));
    }

    @Test
    void thereIsOnePositionAfterEachMove() {
        new MakeMoveUseCase(store).execute(id, Move.of("e2", "e4"));
        new MakeMoveUseCase(store).execute(id, Move.of("e7", "e5"));
        assertEquals(3, retrievePositions.execute(id).size());
    }

    @Test
    void positionAfterAMoveHasThePieceMoved() {
        new MakeMoveUseCase(store).execute(id, Move.of("e2", "e4"));
        assertEquals(Optional.of(WhitePawn), retrievePositions.execute(id).getLast().board().pieceAt(Square.at("e4")));
    }

    @Test
    void unknownGameIsNotFound() {
        assertThrows(GameNotFoundException.class, () -> retrievePositions.execute("unknown"));
    }
}
