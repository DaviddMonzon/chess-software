package software.ulpgc.chess.playerservice.architecture.usecases;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import software.ulpgc.chess.playerservice.architecture.model.GameResult;
import software.ulpgc.chess.playerservice.architecture.model.Player;
import software.ulpgc.chess.playerservice.architecture.model.SkillLevel;
import software.ulpgc.chess.playerservice.infrastructure.adapters.persistence.InMemoryPlayerStore;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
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
        recordResult.execute("match-1", "Magnus", "Hikaru", GameResult.WhiteWins);
        assertEquals(Optional.of(new Player("Magnus", 820, 820, 1, 0, 0)), store.load("Magnus"));
        assertEquals(Optional.of(new Player("Hikaru", 780, 800, 0, 0, 1)), store.load("Hikaru"));
    }

    @Test
    void drawUpdatesAndStoresBothPlayers() {
        recordResult.execute("match-1", "Magnus", "Hikaru", GameResult.Draw);
        assertEquals(Optional.of(new Player("Magnus", 800, 800, 0, 1, 0)), store.load("Magnus"));
        assertEquals(Optional.of(new Player("Hikaru", 800, 800, 0, 1, 0)), store.load("Hikaru"));
    }

    @Test
    void nicknamesKeepTheirRegisteredCase() {
        recordResult.execute("match-1", "magnus", "HIKARU", GameResult.BlackWins);
        assertEquals("Magnus", store.load("Magnus").orElseThrow().nickname());
        assertEquals("Hikaru", store.load("Hikaru").orElseThrow().nickname());
    }

    @Test
    void unknownWhiteIsNotFound() {
        assertThrows(PlayerNotFoundException.class, () -> recordResult.execute("match-1", "Fabiano", "Hikaru", GameResult.Draw));
    }

    @Test
    void unknownBlackIsNotFound() {
        assertThrows(PlayerNotFoundException.class, () -> recordResult.execute("match-1", "Magnus", "Fabiano", GameResult.Draw));
    }

    @Test
    void playerCannotPlayAgainstThemselves() {
        assertThrows(IllegalArgumentException.class, () -> recordResult.execute("match-1", "Magnus", "magnus", GameResult.Draw));
    }

    @Test
    void failedResultChangesNothing() {
        assertThrows(PlayerNotFoundException.class, () -> recordResult.execute("match-1", "Magnus", "Fabiano", GameResult.WhiteWins));
        assertEquals(Optional.of(Player.of("Magnus", SkillLevel.Beginner)), store.load("Magnus"));
    }

    @Test
    void repeatedMatchIsRejected() {
        recordResult.execute("match-1", "Magnus", "Hikaru", GameResult.WhiteWins);
        assertThrows(ResultAlreadyRecordedException.class, () -> recordResult.execute("match-1", "Magnus", "Hikaru", GameResult.WhiteWins));
    }

    @Test
    void repeatedMatchChangesNothing() {
        recordResult.execute("match-1", "Magnus", "Hikaru", GameResult.WhiteWins);
        assertThrows(ResultAlreadyRecordedException.class, () -> recordResult.execute("match-1", "Magnus", "Hikaru", GameResult.BlackWins));
        assertEquals(Optional.of(new Player("Magnus", 820, 820, 1, 0, 0)), store.load("Magnus"));
    }

    @Test
    void differentMatchesAreBothRecorded() {
        recordResult.execute("match-1", "Magnus", "Hikaru", GameResult.WhiteWins);
        recordResult.execute("match-2", "Magnus", "Hikaru", GameResult.WhiteWins);
        assertEquals(2, store.load("Magnus").orElseThrow().wins());
    }

    @Test
    void failedResultIsNotMarkedAsRecorded() {
        assertThrows(PlayerNotFoundException.class, () -> recordResult.execute("match-1", "Magnus", "Fabiano", GameResult.WhiteWins));
        assertFalse(store.isRecorded("match-1"));
    }
}
