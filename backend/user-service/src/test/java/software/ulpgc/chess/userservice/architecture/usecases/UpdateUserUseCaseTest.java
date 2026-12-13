package software.ulpgc.chess.userservice.architecture.usecases;

import org.junit.jupiter.api.Test;
import software.ulpgc.chess.userservice.architecture.model.Gender;
import software.ulpgc.chess.userservice.architecture.model.User;
import software.ulpgc.chess.userservice.infrastructure.adapters.persistence.InMemoryUserStore;

import java.time.LocalDate;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

public class UpdateUserUseCaseTest {
    private final InMemoryUserStore store = new InMemoryUserStore();
    private final UpdateUserUseCase updateUser = new UpdateUserUseCase(store);
    private final User pat = new User("PatElCartero", "Pat", LocalDate.of(1990, 3, 8), Gender.Male, Optional.empty());
    private final User newPat = new User("PatElCartero", "Patricio", LocalDate.of(1991, 4, 9), Gender.Male, Optional.of("https://example.com/pat.png"));

    @Test
    void updatedUserIsStored() {
        store.save(pat);
        updateUser.execute(newPat);
        assertEquals(Optional.of(newPat), store.load("PatElCartero"));
    }

    @Test
    void updatedUserIsReturned() {
        store.save(pat);
        assertEquals(newPat, updateUser.execute(newPat));
    }

    @Test
    void nicknameKeepsItsRegisteredCase() {
        store.save(pat);
        User update = new User("patelcartero", "Patricio", LocalDate.of(1991, 4, 9), Gender.Male, Optional.empty());
        assertEquals("PatElCartero", updateUser.execute(update).nickname());
    }

    @Test
    void unknownUserIsRejected() {
        assertThrows(UserNotFoundException.class, () -> updateUser.execute(newPat));
    }
}
