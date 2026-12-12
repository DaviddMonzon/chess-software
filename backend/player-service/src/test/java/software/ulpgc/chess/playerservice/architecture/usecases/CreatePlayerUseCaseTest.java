package software.ulpgc.chess.playerservice.architecture.usecases;

import org.junit.jupiter.api.Test;
import software.ulpgc.chess.playerservice.architecture.model.Player;
import software.ulpgc.chess.playerservice.architecture.model.SkillLevel;
import software.ulpgc.chess.playerservice.infrastructure.adapters.persistence.InMemoryPlayerStore;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

public class CreatePlayerUseCaseTest {
    private final InMemoryPlayerStore store = new InMemoryPlayerStore();
    private final CreatePlayerUseCase createPlayer = new CreatePlayerUseCase(store);

    @Test
    void createdPlayerIsStoredAndReturned() {
        Player magnus = createPlayer.execute("Magnus", SkillLevel.Advanced);
        assertEquals(new Player("Magnus", 1600, 1600, 0, 0, 0), magnus);
        assertEquals(Optional.of(magnus), store.load("Magnus"));
    }

    @Test
    void cannotCreateAnExistingPlayer() {
        createPlayer.execute("Magnus", SkillLevel.Advanced);
        assertThrows(PlayerAlreadyExistsException.class, () -> createPlayer.execute("Magnus", SkillLevel.Beginner));
    }

    @Test
    void cannotCreateAnExistingPlayerWithDifferentCase() {
        createPlayer.execute("Magnus", SkillLevel.Advanced);
        assertThrows(PlayerAlreadyExistsException.class, () -> createPlayer.execute("MAGNUS", SkillLevel.Beginner));
    }

    @Test
    void existingPlayerIsNotOverwritten() {
        createPlayer.execute("Magnus", SkillLevel.Advanced);
        assertThrows(PlayerAlreadyExistsException.class, () -> createPlayer.execute("Magnus", SkillLevel.Beginner));
        assertEquals(1600, store.load("Magnus").orElseThrow().rating());
    }
}
