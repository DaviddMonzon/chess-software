package software.ulpgc.chess.matchservice.architecture.usecases;

import org.junit.jupiter.api.Test;
import software.ulpgc.chess.matchservice.architecture.model.Color;
import software.ulpgc.chess.matchservice.architecture.model.Match;
import software.ulpgc.chess.matchservice.infrastructure.adapters.persistence.InMemoryMatchStore;

import java.time.Instant;
import java.time.temporal.ChronoUnit;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class CreateMatchUseCaseTest {
    private final InMemoryMatchStore store = new InMemoryMatchStore();
    private final CreateMatchUseCase createMatch = new CreateMatchUseCase(store, new FakeGameGateway(Color.White), new FakePlayerGateway());

    @Test
    void createdMatchIsStoredWithCreatorAsWhiteAndAwaitingOpponent() {
        String id = createMatch.execute("alice");
        Match match = store.load(id).orElseThrow();
        assertEquals(Match.of(id, "g1", "alice", match.createdAt()), match);
    }

    @Test
    void createdMatchIsDatedAtTheMomentOfCreation() {
        Instant before = Instant.now().truncatedTo(ChronoUnit.MILLIS);
        Instant createdAt = store.load(createMatch.execute("alice")).orElseThrow().createdAt();
        assertTrue(!createdAt.isBefore(before) && !createdAt.isAfter(Instant.now()));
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
