package software.ulpgc.chess.matchservice.architecture.usecases;

import org.junit.jupiter.api.Test;
import software.ulpgc.chess.matchservice.architecture.model.Color;
import software.ulpgc.chess.matchservice.infrastructure.adapters.persistence.InMemoryMatchStore;

import java.util.Optional;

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
}
