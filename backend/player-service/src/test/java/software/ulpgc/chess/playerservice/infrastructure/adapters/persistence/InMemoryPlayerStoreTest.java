package software.ulpgc.chess.playerservice.infrastructure.adapters.persistence;

import org.junit.jupiter.api.Test;
import software.ulpgc.chess.playerservice.architecture.model.Player;
import software.ulpgc.chess.playerservice.architecture.model.SkillLevel;

import java.util.Optional;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class InMemoryPlayerStoreTest {
    private final InMemoryPlayerStore store = new InMemoryPlayerStore();

    @Test
    void savedPlayerIsLoaded() {
        Player magnus = Player.of("Magnus", SkillLevel.Advanced);
        store.save(magnus);
        assertEquals(Optional.of(magnus), store.load("Magnus"));
    }

    @Test
    void allPlayersAreLoaded() {
        Player magnus = Player.of("Magnus", SkillLevel.Advanced);
        Player hikaru = Player.of("Hikaru", SkillLevel.Beginner);
        store.save(magnus);
        store.save(hikaru);
        assertEquals(Set.of(magnus, hikaru), Set.copyOf(store.loadAll()));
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

    @Test
    void unknownMatchIsNotRecorded() {
        assertFalse(store.isRecorded("match-1"));
    }

    @Test
    void recordedMatchSavesBothPlayers() {
        Player magnus = new Player("Magnus", 1620, 1620, 1, 0, 0);
        Player hikaru = new Player("Hikaru", 1580, 1600, 0, 0, 1);
        store.record("match-1", magnus, hikaru);
        assertTrue(store.isRecorded("match-1"));
        assertEquals(Optional.of(magnus), store.load("Magnus"));
        assertEquals(Optional.of(hikaru), store.load("Hikaru"));
    }

    @Test
    void sameMatchCannotBeRecordedTwice() {
        store.record("match-1", Player.of("Magnus", SkillLevel.Advanced), Player.of("Hikaru", SkillLevel.Advanced));
        assertThrows(IllegalStateException.class, () -> store.record("match-1", Player.of("Magnus", SkillLevel.Advanced), Player.of("Hikaru", SkillLevel.Advanced)));
    }
}
