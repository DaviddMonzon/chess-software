package software.ulpgc.chess.matchservice.architecture.usecases;

import org.junit.jupiter.api.Test;
import software.ulpgc.chess.matchservice.architecture.model.Color;
import software.ulpgc.chess.matchservice.architecture.model.Match;
import software.ulpgc.chess.matchservice.infrastructure.adapters.persistence.InMemoryMatchStore;

import java.time.LocalDate;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

public class CreateMatchUseCaseTest {
    private final InMemoryMatchStore store = new InMemoryMatchStore();
    private final CreateMatchUseCase createMatch = new CreateMatchUseCase(store, new FakeGameGateway(Color.White), new FakePlayerGateway());

    @Test
    void createdMatchIsStoredWithCreatorAsWhiteAndAwaitingOpponent() {
        String id = createMatch.execute("alice");
        assertEquals(Optional.of(Match.of(id, "g1", "alice", LocalDate.now())), store.load(id));
    }

    @Test
    void eachCreatedMatchHasItsOwnId() {
        assertNotEquals(createMatch.execute("alice"), createMatch.execute("alice"));
    }

    @Test
    void unknownPlayerCannotCreateAMatch() {
        assertThrows(PlayerNotFoundException.class, () -> createMatch.execute("mallory"));
    }
}
