package software.ulpgc.chess.playerservice.architecture.usecases;

import org.junit.jupiter.api.Test;
import software.ulpgc.chess.playerservice.architecture.model.Player;
import software.ulpgc.chess.playerservice.architecture.model.SkillLevel;
import software.ulpgc.chess.playerservice.infrastructure.adapters.persistence.InMemoryPlayerStore;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

public class RetrievePlayerUseCaseTest {
    private final InMemoryPlayerStore store = new InMemoryPlayerStore();
    private final RetrievePlayerUseCase retrievePlayer = new RetrievePlayerUseCase(store);

    @Test
    void storedPlayerIsRetrieved() {
        Player magnus = Player.of("Magnus", SkillLevel.Advanced);
        store.save(magnus);
        assertEquals(magnus, retrievePlayer.execute("magnus"));
    }

    @Test
    void unknownPlayerIsNotFound() {
        assertThrows(PlayerNotFoundException.class, () -> retrievePlayer.execute("Magnus"));
    }
}
