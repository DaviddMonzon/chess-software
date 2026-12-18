package software.ulpgc.chess.gameservice.architecture.usecases;

import org.junit.jupiter.api.Test;
import software.ulpgc.chess.gameservice.architecture.domain.LegalMoves;
import software.ulpgc.chess.gameservice.architecture.model.Board;
import software.ulpgc.chess.gameservice.architecture.model.GameOverview;
import software.ulpgc.chess.gameservice.architecture.model.Move;
import software.ulpgc.chess.gameservice.architecture.model.Position;
import software.ulpgc.chess.gameservice.architecture.model.Square;
import software.ulpgc.chess.gameservice.infrastructure.adapters.persistence.InMemoryGameStore;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static software.ulpgc.chess.gameservice.architecture.model.Color.Black;
import static software.ulpgc.chess.gameservice.architecture.model.Color.White;
import static software.ulpgc.chess.gameservice.architecture.model.GameStatus.Checkmate;
import static software.ulpgc.chess.gameservice.architecture.model.GameStatus.WhiteResigned;
import static software.ulpgc.chess.gameservice.architecture.model.GameStatus.Ongoing;
import static software.ulpgc.chess.gameservice.architecture.model.Piece.WhitePawn;

public class RetrieveGameUseCaseTest {
    private final InMemoryGameStore store = new InMemoryGameStore();
    private final String id = new CreateGameUseCase(store).execute();
    private final MakeMoveUseCase makeMove = new MakeMoveUseCase(store);
    private final RetrieveGameUseCase retrieveGame = new RetrieveGameUseCase(store);

    @Test
    void newGameHasNoMovesTheInitialBoardAndWhiteToMove() {
        assertEquals(new GameOverview(List.of(), Board.initial(), White, Ongoing, new LegalMoves(Position.initial()).all()), retrieveGame.execute(id));
    }

    @Test
    void overviewIncludesTheMovesMade() {
        makeMove.execute(id, Move.of("e2", "e4"));
        assertEquals(List.of(Move.of("e2", "e4")), retrieveGame.execute(id).moves());
    }

    @Test
    void overviewShowsTheBoardAndTurnAfterTheMoves() {
        makeMove.execute(id, Move.of("e2", "e4"));
        GameOverview overview = retrieveGame.execute(id);
        assertEquals(Optional.of(WhitePawn), overview.board().pieceAt(Square.at("e4")));
        assertEquals(Black, overview.turn());
    }

    @Test
    void overviewShowsCheckmate() {
        makeMove.execute(id, Move.of("f2", "f3"));
        makeMove.execute(id, Move.of("e7", "e5"));
        makeMove.execute(id, Move.of("g2", "g4"));
        makeMove.execute(id, Move.of("d8", "h4"));
        assertEquals(Checkmate, retrieveGame.execute(id).status());
    }

    @Test
    void unknownGameIsRejected() {
        assertThrows(GameNotFoundException.class, () -> retrieveGame.execute("unknown"));
    }

    @Test
    void overviewShowsTheResignation() {
        new ResignGameUseCase(store).execute(id, White);
        assertEquals(WhiteResigned, retrieveGame.execute(id).status());
    }

    @Test
    void newGameHasTwentyLegalMoves() {
        assertEquals(20, retrieveGame.execute(id).legalMoves().size());
    }

    @Test
    void legalMovesBelongToThePlayerToMove() {
        makeMove.execute(id, Move.of("e2", "e4"));
        assertTrue(retrieveGame.execute(id).legalMoves().contains(Move.of("e7", "e5")));
    }

    @Test
    void checkmatedGameHasNoLegalMoves() {
        makeMove.execute(id, Move.of("f2", "f3"));
        makeMove.execute(id, Move.of("e7", "e5"));
        makeMove.execute(id, Move.of("g2", "g4"));
        makeMove.execute(id, Move.of("d8", "h4"));
        assertEquals(List.of(), retrieveGame.execute(id).legalMoves());
    }

    @Test
    void resignedGameHasNoLegalMoves() {
        new ResignGameUseCase(store).execute(id, White);
        assertEquals(List.of(), retrieveGame.execute(id).legalMoves());
    }
}
