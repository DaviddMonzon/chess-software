package software.ulpgc.chess.matchservice.architecture.usecases;

import org.junit.jupiter.api.Test;
import software.ulpgc.chess.matchservice.architecture.model.Color;
import software.ulpgc.chess.matchservice.infrastructure.adapters.persistence.InMemoryMatchStore;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

public class RetrieveScoresheetUseCaseTest {
    private final MatchLocks locks = new MatchLocks();
    private final InMemoryMatchStore store = new InMemoryMatchStore();
    private final FakeGameGateway games = new FakeGameGateway(Color.White);
    private final String id = new CreateMatchUseCase(store, games, new FakePlayerGateway()).execute("alice");
    private final RetrieveScoresheetUseCase retrieveScoresheet = new RetrieveScoresheetUseCase(store, games);

    @Test
    void scoresheetIsAskedWithThePlayersAndTheDateOfTheMatch() {
        new JoinMatchUseCase(store, new FakePlayerGateway(), locks).execute(id, "bob");
        assertEquals("alice bob " + store.load(id).orElseThrow().createdAt(), retrieveScoresheet.execute(id));
    }

    @Test
    void matchWithoutOpponentHasAnUnknownBlackPlayer() {
        assertEquals("alice ? " + store.load(id).orElseThrow().createdAt(), retrieveScoresheet.execute(id));
    }

    @Test
    void unknownMatchIsNotFound() {
        assertThrows(MatchNotFoundException.class, () -> retrieveScoresheet.execute("unknown"));
    }
}
