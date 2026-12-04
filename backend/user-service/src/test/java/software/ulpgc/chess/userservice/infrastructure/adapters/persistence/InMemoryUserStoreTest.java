package software.ulpgc.chess.userservice.infrastructure.adapters.persistence;

import org.junit.jupiter.api.Test;
import software.ulpgc.chess.userservice.architecture.model.Gender;
import software.ulpgc.chess.userservice.architecture.model.User;

import java.time.LocalDate;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class InMemoryUserStoreTest {
    private final User user = new User("PatElCartero", "Pat", LocalDate.of(1990, 3, 8), Gender.Male, Optional.empty());
    private final InMemoryUserStore store = new InMemoryUserStore();

    @Test
    void loadsASavedUser() {
        store.save(user);
        assertEquals(Optional.of(user), store.load("PatElCartero"));
    }

    @Test
    void loadIgnoresCase() {
        store.save(user);
        assertEquals(Optional.of(user), store.load("patelcartero"));
    }

    @Test
    void unknownNicknameLoadsNothing() {
        assertTrue(store.load("PatElCartero").isEmpty());
    }

    @Test
    void deletesAUser() {
        store.save(user);
        store.delete("PatElCartero");
        assertTrue(store.load("PatElCartero").isEmpty());
    }

    @Test
    void deleteIgnoresCase() {
        store.save(user);
        store.delete("PATELCARTERO");
        assertTrue(store.load("PatElCartero").isEmpty());
    }
}
