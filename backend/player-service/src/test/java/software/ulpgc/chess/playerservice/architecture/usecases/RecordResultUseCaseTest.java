package software.ulpgc.chess.playerservice.architecture.usecases;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import software.ulpgc.chess.playerservice.architecture.model.GameResult;
import software.ulpgc.chess.playerservice.architecture.model.Player;
import software.ulpgc.chess.playerservice.architecture.model.SkillLevel;
import software.ulpgc.chess.playerservice.infrastructure.adapters.persistence.InMemoryPlayerStore;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

public class RecordResultUseCaseTest {
    private final InMemoryPlayerStore store = new InMemoryPlayerStore();
    private final RecordResultUseCase recordResult = new RecordResultUseCase(store);

    @BeforeEach
    void storePlayers() {
        store.save(Player.of("Magnus", SkillLevel.Beginner));
        store.save(Player.of("Hikaru", SkillLevel.Beginner));
    }

    @Test
    void resultUpdatesAndStoresBothPlayers() {
        recordResult.execute("Magnus", "Hikaru", GameResult.WhiteWins);
        assertEquals(Optional.of(new Player("Magnus", 820, 820, 1, 0, 0)), store.load("Magnus"));
        assertEquals(Optional.of(new Player("Hikaru", 780, 800, 0, 0, 1)), store.load("Hikaru"));
    }

    @Test
    void unknownPlayerIsNotFound() {
        assertThrows(PlayerNotFoundException.class, () -> recordResult.execute("Magnus", "Fabiano", GameResult.Draw));
    }

    @Test
    void playerCannotPlayAgainstThemselves() {
        assertThrows(IllegalArgumentException.class, () -> recordResult.execute("Magnus", "magnus", GameResult.Draw));
    }

    @Test
    void failedResultChangesNothing() {
        assertThrows(PlayerNotFoundException.class, () -> recordResult.execute("Magnus", "Fabiano", GameResult.WhiteWins));
        assertEquals(Optional.of(Player.of("Magnus", SkillLevel.Beginner)), store.load("Magnus"));
    }
}
