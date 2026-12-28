package software.ulpgc.chess.matchservice.architecture.usecases;

import org.junit.jupiter.api.Test;
import software.ulpgc.chess.matchservice.architecture.model.Color;
import software.ulpgc.chess.matchservice.infrastructure.adapters.persistence.InMemoryMatchStore;

import java.util.List;
import java.util.Optional;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

public class JoinMatchUseCaseTest {
    private final MatchLocks locks = new MatchLocks();
    private final InMemoryMatchStore store = new InMemoryMatchStore();
    private final FakePlayerGateway players = new FakePlayerGateway();
    private final String id = new CreateMatchUseCase(store, new FakeGameGateway(Color.White), players).execute("alice");
    private final JoinMatchUseCase joinMatch = new JoinMatchUseCase(store, players, locks);

    @Test
    void joinedPlayerIsStoredAsBlack() {
        joinMatch.execute(id, "bob");
        assertEquals(Optional.of("bob"), store.load(id).orElseThrow().black());
    }

    @Test
    void cannotJoinAMatchThatAlreadyHasAnOpponent() {
        joinMatch.execute(id, "bob");
        assertThrows(MatchFullException.class, () -> joinMatch.execute(id, "carol"));
    }

    @Test
    void cannotJoinACancelledMatch() {
        new ResignMatchUseCase(store, new FakeGameGateway(Color.White), new MatchCompletion(store, players), locks).execute(id, "alice");
        assertThrows(GameOverException.class, () -> joinMatch.execute(id, "bob"));
    }

    @Test
    void cannotJoinYourOwnMatch() {
        assertThrows(OwnMatchException.class, () -> joinMatch.execute(id, "alice"));
    }

    @Test
    void unknownPlayerCannotJoin() {
        assertThrows(PlayerNotFoundException.class, () -> joinMatch.execute(id, "mallory"));
    }

    @Test
    void unknownMatchIsNotFound() {
        assertThrows(MatchNotFoundException.class, () -> joinMatch.execute("unknown", "bob"));
    }

    @Test
    void onlyOneOfTwoPlayersJoiningAtOnceGetsIn() {
        SlowMatchStore slowStore = new SlowMatchStore();
        String match = new CreateMatchUseCase(slowStore, new FakeGameGateway(Color.White), players).execute("alice");
        JoinMatchUseCase join = new JoinMatchUseCase(slowStore, players, locks);
        try (ExecutorService executor = Executors.newFixedThreadPool(2)) {
            List<Future<?>> joins = Stream.of("bob", "carol").<Future<?>>map(player -> executor.submit(() -> join.execute(match, player))).toList();
            assertEquals(1, joins.stream().filter(this::foundTheMatchFull).count());
        }
    }

    private boolean foundTheMatchFull(Future<?> join) {
        try {
            join.get();
            return false;
        } catch (ExecutionException e) {
            return e.getCause() instanceof MatchFullException;
        } catch (InterruptedException e) {
            throw new IllegalStateException(e);
        }
    }
}
