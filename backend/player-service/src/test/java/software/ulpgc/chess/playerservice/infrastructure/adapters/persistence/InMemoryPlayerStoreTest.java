package software.ulpgc.chess.playerservice.infrastructure.adapters.persistence;

import org.junit.jupiter.api.Test;
import software.ulpgc.chess.playerservice.architecture.model.Player;
import software.ulpgc.chess.playerservice.architecture.model.SkillLevel;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;

public class InMemoryPlayerStoreTest {
    private final InMemoryPlayerStore store = new InMemoryPlayerStore();

    @Test
    void savedPlayerIsLoaded() {
        Player magnus = Player.of("Magnus", SkillLevel.Advanced);
        store.save(magnus);
        assertEquals(Optional.of(magnus), store.load("Magnus"));
    }

    @Test
    void nicknameIsCaseInsensitive() {
        Player magnus = Player.of("Magnus", SkillLevel.Advanced);
        store.save(magnus);
        assertEquals(Optional.of(magnus), store.load("mAGNUS"));
    }

    @Test
    void unknownPlayerIsEmpty() {
        assertEquals(Optional.empty(), store.load("Magnus"));
    }

    @Test
    void savingAgainReplacesThePlayer() {
        store.save(Player.of("Magnus", SkillLevel.Advanced));
        Player updated = new Player("Magnus", 1620, 1620, 1, 0, 0);
        store.save(updated);
        assertEquals(Optional.of(updated), store.load("Magnus"));
    }
}
