package software.ulpgc.chess.matchservice.architecture.usecases;

import org.junit.jupiter.api.Test;
import software.ulpgc.chess.matchservice.architecture.model.Color;
import software.ulpgc.chess.matchservice.architecture.model.GameResult;
import software.ulpgc.chess.matchservice.infrastructure.adapters.persistence.InMemoryMatchStore;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

public class ResignMatchUseCaseTest {
    private final MatchLocks locks = new MatchLocks();
    private final InMemoryMatchStore store = new InMemoryMatchStore();
    private final FakeGameGateway games = new FakeGameGateway(Color.White);
    private final FakePlayerGateway players = new FakePlayerGateway();
    private final String id = new CreateMatchUseCase(store, games, players).execute("alice");
    private final ResignMatchUseCase resignMatch = resignMatchWith(games);

    @Test
    void resignationIsForwardedWithThePlayerColor() {
        bobJoins();
        assertEquals(Optional.of(GameResult.WhiteWins), resignMatch.execute(id, "bob").result());
        assertEquals(Color.Black, games.resignedColor());
    }

    @Test
    void opponentWinsTheMatchAndItIsRecorded() {
        bobJoins();
        resignMatch.execute(id, "alice");
        assertEquals(Optional.of(GameResult.BlackWins), store.load(id).orElseThrow().result());
        assertEquals(List.of(id + " alice bob BlackWins"), players.recorded());
    }

    @Test
    void resigningBeforeAnyMoveAbortsTheMatch() {
        bobJoins();
        assertEquals(Optional.of(GameResult.Aborted), resignMatchWith(new FakeGameGateway(Color.White, "Ongoing", 0)).execute(id, "bob").result());
        assertEquals(Optional.of(GameResult.Aborted), store.load(id).orElseThrow().result());
    }

    @Test
    void abortedMatchIsNotRatedNorSentToTheGame() {
        bobJoins();
        FakeGameGateway newGame = new FakeGameGateway(Color.White, "Ongoing", 0);
        resignMatchWith(newGame).execute(id, "alice");
        assertEquals(List.of(), players.recorded());
        assertNull(newGame.resignedColor());
    }

    @Test
    void outsiderCannotResign() {
        bobJoins();
        assertThrows(NotAPlayerException.class, () -> resignMatch.execute(id, "carol"));
    }

    @Test
    void resigningWhileAwaitingOpponentCancelsTheMatch() {
        assertEquals(Optional.of(GameResult.Aborted), resignMatch.execute(id, "alice").result());
        assertEquals(Optional.of(GameResult.Aborted), store.load(id).orElseThrow().result());
        assertEquals(List.of(), players.recorded());
    }

    @Test
    void onlyTheCreatorCanCancelAMatchAwaitingOpponent() {
        assertThrows(NotAPlayerException.class, () -> resignMatch.execute(id, "bob"));
    }

    @Test
    void cancelledMatchCannotBeCancelledAgain() {
        resignMatch.execute(id, "alice");
        assertThrows(GameOverException.class, () -> resignMatch.execute(id, "alice"));
    }

    @Test
    void cannotResignAFinishedMatch() {
        bobJoins();
        resignMatch.execute(id, "alice");
        assertThrows(GameOverException.class, () -> resignMatch.execute(id, "bob"));
    }

    @Test
    void unknownMatchIsNotFound() {
        assertThrows(MatchNotFoundException.class, () -> resignMatch.execute("unknown", "alice"));
    }

    private ResignMatchUseCase resignMatchWith(FakeGameGateway gateway) {
        return new ResignMatchUseCase(store, gateway, new MatchCompletion(store, players), locks);
    }

    private void bobJoins() {
        new JoinMatchUseCase(store, players, locks).execute(id, "bob");
    }
}
