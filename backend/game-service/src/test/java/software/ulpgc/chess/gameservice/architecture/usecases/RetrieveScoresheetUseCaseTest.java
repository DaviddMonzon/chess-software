package software.ulpgc.chess.gameservice.architecture.usecases;

import org.junit.jupiter.api.Test;
import software.ulpgc.chess.gameservice.architecture.model.Move;
import software.ulpgc.chess.gameservice.architecture.model.notation.AlgebraicMove;
import software.ulpgc.chess.gameservice.architecture.model.notation.Scoresheet;
import software.ulpgc.chess.gameservice.infrastructure.adapters.persistence.InMemoryGameStore;

import java.util.List;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static software.ulpgc.chess.gameservice.architecture.model.Color.Black;
import static software.ulpgc.chess.gameservice.architecture.model.Color.White;
import static software.ulpgc.chess.gameservice.architecture.model.GameStatus.BlackResigned;
import static software.ulpgc.chess.gameservice.architecture.model.GameStatus.Checkmate;
import static software.ulpgc.chess.gameservice.architecture.model.GameStatus.Ongoing;

public class RetrieveScoresheetUseCaseTest {
    private final InMemoryGameStore store = new InMemoryGameStore();
    private final String id = new CreateGameUseCase(store).execute();
    private final MakeMoveUseCase makeMove = new MakeMoveUseCase(store);
    private final RetrieveScoresheetUseCase retrieveScoresheet = new RetrieveScoresheetUseCase(store);

    @Test
    void newGameHasAnEmptyScoresheetWithWhiteToMove() {
        assertEquals(Scoresheet.of(List.of(), White, Ongoing), retrieveScoresheet.execute(id));
    }

    @Test
    void movesAreWrittenInAlgebraicNotation() {
        play("e2e4", "e7e5", "g1f3");
        assertEquals(algebraic("e4", "e5", "Nf3"), retrieveScoresheet.execute(id).moves());
        assertEquals(Black, retrieveScoresheet.execute(id).turn());
    }

    @Test
    void checkmateIsRecordedInTheLastMoveAndTheStatus() {
        play("f2f3", "e7e5", "g2g4", "d8h4");
        Scoresheet scoresheet = retrieveScoresheet.execute(id);
        assertEquals(algebraic("f3", "e5", "g4", "Qh4#"), scoresheet.moves());
        assertEquals(Checkmate, scoresheet.status());
    }

    @Test
    void resignationIsRecordedInTheStatus() {
        play("e2e4");
        new ResignGameUseCase(store).execute(id, Black);
        assertEquals(BlackResigned, retrieveScoresheet.execute(id).status());
    }

    @Test
    void morphysOperaGameIsWrittenAsInTheChessLiterature() {
        play("e2e4", "e7e5", "g1f3", "d7d6", "d2d4", "c8g4", "d4e5", "g4f3", "d1f3", "d6e5", "f1c4", "g8f6",
                "f3b3", "d8e7", "b1c3", "c7c6", "c1g5", "b7b5", "c3b5", "c6b5", "c4b5", "b8d7", "e1c1", "a8d8",
                "d1d7", "d8d7", "h1d1", "e7e6", "b5d7", "f6d7", "b3b8", "d7b8", "d1d8");
        assertEquals(algebraic("e4", "e5", "Nf3", "d6", "d4", "Bg4", "dxe5", "Bxf3", "Qxf3", "dxe5", "Bc4", "Nf6",
                "Qb3", "Qe7", "Nc3", "c6", "Bg5", "b5", "Nxb5", "cxb5", "Bxb5+", "Nbd7", "O-O-O", "Rd8",
                "Rxd7", "Rxd7", "Rd1", "Qe6", "Bxd7+", "Nxd7", "Qb8+", "Nxb8", "Rd8#"), retrieveScoresheet.execute(id).moves());
    }

    @Test
    void unknownGameIsRejected() {
        assertThrows(GameNotFoundException.class, () -> retrieveScoresheet.execute("unknown"));
    }

    private void play(String... moves) {
        Stream.of(moves).forEach(move -> makeMove.execute(id, Move.of(move.substring(0, 2), move.substring(2))));
    }

    private static List<AlgebraicMove> algebraic(String... moves) {
        return Stream.of(moves).map(AlgebraicMove::new).toList();
    }
}
