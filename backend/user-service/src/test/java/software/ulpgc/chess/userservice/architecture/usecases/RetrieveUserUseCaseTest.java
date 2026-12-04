package software.ulpgc.chess.userservice.architecture.usecases;

import org.junit.jupiter.api.Test;
import software.ulpgc.chess.userservice.architecture.model.Gender;
import software.ulpgc.chess.userservice.architecture.model.User;
import software.ulpgc.chess.userservice.infrastructure.adapters.persistence.InMemoryUserStore;

import java.time.LocalDate;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

public class RetrieveUserUseCaseTest {
    private final User pat = new User("PatElCartero", "Pat", LocalDate.of(1990, 3, 8), Gender.Male, Optional.empty());
    private final InMemoryUserStore store = new InMemoryUserStore();
    private final RetrieveUserUseCase retrieveUser = new RetrieveUserUseCase(store);

    @Test
    void retrievesARegisteredUser() {
        store.save(pat);
        assertEquals(pat, retrieveUser.execute("PatElCartero"));
    }

    @Test
    void retrievesIgnoringCase() {
        store.save(pat);
        assertEquals(pat, retrieveUser.execute("patelcartero"));
    }

    @Test
    void unknownUserIsNotFound() {
        assertThrows(UserNotFoundException.class, () -> retrieveUser.execute("PatElCartero"));
    }
}
