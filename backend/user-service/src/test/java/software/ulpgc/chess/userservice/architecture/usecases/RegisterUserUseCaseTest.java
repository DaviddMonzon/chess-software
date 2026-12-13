package software.ulpgc.chess.userservice.architecture.usecases;

import org.junit.jupiter.api.Test;
import software.ulpgc.chess.userservice.architecture.model.Gender;
import software.ulpgc.chess.userservice.architecture.model.User;
import software.ulpgc.chess.userservice.infrastructure.adapters.persistence.InMemoryUserStore;

import java.time.LocalDate;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

public class RegisterUserUseCaseTest {
    private final InMemoryUserStore store = new InMemoryUserStore();
    private final RegisterUserUseCase registerUser = new RegisterUserUseCase(store);

    @Test
    void registeredUserIsStored() {
        User pat = userNamed("PatElCartero");
        registerUser.execute(pat);
        assertEquals(Optional.of(pat), store.load("PatElCartero"));
    }

    @Test
    void cannotRegisterATakenNickname() {
        registerUser.execute(userNamed("PatElCartero"));
        assertThrows(UserAlreadyExistsException.class, () -> registerUser.execute(userNamed("PatElCartero")));
    }

    @Test
    void cannotRegisterATakenNicknameWithDifferentCase() {
        registerUser.execute(userNamed("PatElCartero"));
        assertThrows(UserAlreadyExistsException.class, () -> registerUser.execute(userNamed("patelcartero")));
    }

    private static User userNamed(String nickname) {
        return new User(nickname, "Pat", LocalDate.of(1990, 3, 8), Gender.Male, Optional.empty());
    }
}
