package software.ulpgc.chess.matchservice.architecture.usecases;

import org.junit.jupiter.api.Test;
import software.ulpgc.chess.matchservice.architecture.model.Color;
import software.ulpgc.chess.matchservice.infrastructure.adapters.persistence.InMemoryMatchStore;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

public class RetrieveMatchUseCaseTest {
    private final InMemoryMatchStore store = new InMemoryMatchStore();
    private final String id = new CreateMatchUseCase(store, new FakeGameGateway(Color.White), new FakePlayerGateway()).execute("alice");
    private final RetrieveMatchUseCase retrieveMatch = new RetrieveMatchUseCase(store);

    @Test
    void retrievedMatchIsTheStoredOne() {
        assertEquals(store.load(id).orElseThrow(), retrieveMatch.execute(id));
    }

    @Test
    void unknownMatchIsNotFound() {
        assertThrows(MatchNotFoundException.class, () -> retrieveMatch.execute("unknown"));
    }
}
