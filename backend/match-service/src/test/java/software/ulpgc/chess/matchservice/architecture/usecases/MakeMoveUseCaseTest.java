package software.ulpgc.chess.matchservice.architecture.usecases;

import org.junit.jupiter.api.Test;
import software.ulpgc.chess.matchservice.architecture.model.Color;
import software.ulpgc.chess.matchservice.architecture.model.GameResult;
import software.ulpgc.chess.matchservice.architecture.model.Move;
import software.ulpgc.chess.matchservice.infrastructure.adapters.persistence.InMemoryMatchStore;

import java.io.UncheckedIOException;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

public class MakeMoveUseCaseTest {
    private final MatchLocks locks = new MatchLocks();
    private final InMemoryMatchStore store = new InMemoryMatchStore();
    private final FakeGameGateway games = new FakeGameGateway(Color.White);
    private final FakePlayerGateway players = new FakePlayerGateway();
    private final String id = new CreateMatchUseCase(store, games, players).execute("alice");
    private final MakeMoveUseCase makeMove = makeMoveWith(games);
    private final Move move = new Move("e2", "e4", Optional.empty());

    @Test
    void playerWithTheTurnMoves() {
        bobJoins();
        assertEquals("Ongoing", makeMove.execute(id, "alice", move));
    }

    @Test
    void moveIsForwardedToTheGameOfTheMatch() {
        bobJoins();
        makeMove.execute(id, "alice", move);
        assertEquals("g1", games.movedGameId());
        assertEquals(move, games.movedMove());
    }

    @Test
    void playerWithoutTheTurnCannotMove() {
        bobJoins();
        assertThrows(NotYourTurnException.class, () -> makeMove.execute(id, "bob", move));
    }

    @Test
    void outsiderCannotMove() {
        bobJoins();
        assertThrows(NotAPlayerException.class, () -> makeMove.execute(id, "carol", move));
    }

    @Test
    void cannotMoveWhileAwaitingOpponent() {
        assertThrows(AwaitingOpponentException.class, () -> makeMove.execute(id, "alice", move));
    }

    @Test
    void ongoingGameLeavesTheMatchWithoutResult() {
        bobJoins();
        makeMove.execute(id, "alice", move);
        assertEquals(Optional.empty(), store.load(id).orElseThrow().result());
    }

    @Test
    void checkmateIsWonByThePlayerWhoMovedAndRecorded() {
        bobJoins();
        makeMoveWith(new FakeGameGateway(Color.White, "Checkmate")).execute(id, "alice", move);
        assertEquals(Optional.of(GameResult.WhiteWins), store.load(id).orElseThrow().result());
        assertEquals(List.of(id + " alice bob WhiteWins"), players.recorded());
    }

    @Test
    void stalemateIsADraw() {
        bobJoins();
        makeMoveWith(new FakeGameGateway(Color.Black, "Stalemate")).execute(id, "bob", move);
        assertEquals(Optional.of(GameResult.Draw), store.load(id).orElseThrow().result());
    }

    @Test
    void matchLeftUnfinishedByAFailureIsCompletedOnTheNextMove() {
        bobJoins();
        MakeMoveUseCase mate = makeMoveWith(new FakeGameGateway(Color.White, "Checkmate"));
        players.setAvailable(false);
        assertThrows(UncheckedIOException.class, () -> mate.execute(id, "alice", move));
        assertEquals(Optional.empty(), store.load(id).orElseThrow().result());
        players.setAvailable(true);
        assertThrows(GameOverException.class, () -> mate.execute(id, "bob", move));
        assertEquals(Optional.of(GameResult.WhiteWins), store.load(id).orElseThrow().result());
        assertEquals(List.of(id + " alice bob WhiteWins"), players.recorded());
    }

    @Test
    void cannotMoveInAFinishedMatch() {
        bobJoins();
        store.save(store.load(id).orElseThrow().finishedWith(GameResult.Draw));
        assertThrows(GameOverException.class, () -> makeMove.execute(id, "alice", move));
    }

    @Test
    void unknownMatchIsNotFound() {
        assertThrows(MatchNotFoundException.class, () -> makeMove.execute("unknown", "alice", move));
    }

    private MakeMoveUseCase makeMoveWith(FakeGameGateway gateway) {
        return new MakeMoveUseCase(store, gateway, new MatchCompletion(store, players), locks);
    }

    private void bobJoins() {
        new JoinMatchUseCase(store, players, locks).execute(id, "bob");
    }
}
