package software.ulpgc.chess.matchservice.architecture.usecases;

import org.junit.jupiter.api.Test;
import software.ulpgc.chess.matchservice.architecture.model.Color;
import software.ulpgc.chess.matchservice.architecture.model.GameResult;
import software.ulpgc.chess.matchservice.infrastructure.adapters.persistence.InMemoryMatchStore;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

public class RetrieveMatchUseCaseTest {
    private final MatchLocks locks = new MatchLocks();
    private final InMemoryMatchStore store = new InMemoryMatchStore();
    private final FakePlayerGateway players = new FakePlayerGateway();
    private final String id = new CreateMatchUseCase(store, new FakeGameGateway(Color.White), players).execute("alice");

    @Test
    void retrievedMatchIsTheStoredOne() {
        assertEquals(store.load(id).orElseThrow(), retrieveMatchWith(new FakeGameGateway(Color.White)).execute(id));
    }

    @Test
    void finishedGameWithoutResultIsCompletedWhenRetrieved() {
        new JoinMatchUseCase(store, players, locks).execute(id, "bob");
        FakeGameGateway checkmated = new FakeGameGateway(Color.Black, "Checkmate");
        checkmated.move("g1", null);
        assertEquals(Optional.of(GameResult.BlackWins), retrieveMatchWith(checkmated).execute(id).result());
        assertEquals(List.of(id + " alice bob BlackWins"), players.recorded());
    }

    @Test
    void unknownMatchIsNotFound() {
        assertThrows(MatchNotFoundException.class, () -> retrieveMatchWith(new FakeGameGateway(Color.White)).execute("unknown"));
    }

    private RetrieveMatchUseCase retrieveMatchWith(FakeGameGateway games) {
        return new RetrieveMatchUseCase(store, games, new MatchCompletion(store, players), locks);
    }
}
