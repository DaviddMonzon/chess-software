package software.ulpgc.chess.userservice.architecture.usecases;

import org.junit.jupiter.api.Test;
import software.ulpgc.chess.userservice.architecture.model.Gender;
import software.ulpgc.chess.userservice.architecture.model.User;
import software.ulpgc.chess.userservice.infrastructure.adapters.persistence.InMemoryUserStore;

import java.time.LocalDate;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class DeleteUserUseCaseTest {
    private final User pat = new User("PatElCartero", "Pat", LocalDate.of(1990, 3, 8), Gender.Male, Optional.empty());
    private final InMemoryUserStore store = new InMemoryUserStore();
    private final DeleteUserUseCase deleteUser = new DeleteUserUseCase(store);

    @Test
    void deletedUserIsNoLongerStored() {
        store.save(pat);
        deleteUser.execute("PatElCartero");
        assertTrue(store.load("PatElCartero").isEmpty());
    }

    @Test
    void deletesIgnoringCase() {
        store.save(pat);
        deleteUser.execute("patelcartero");
        assertTrue(store.load("PatElCartero").isEmpty());
    }

    @Test
    void unknownUserIsNotFound() {
        assertThrows(UserNotFoundException.class, () -> deleteUser.execute("PatElCartero"));
    }
}
