package software.ulpgc.chess.userservice.architecture.usecases;

import org.junit.jupiter.api.Test;
import software.ulpgc.chess.userservice.architecture.model.Gender;
import software.ulpgc.chess.userservice.architecture.model.User;
import software.ulpgc.chess.userservice.infrastructure.adapters.persistence.InMemoryUserStore;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

public class RegisterUserUseCaseTest {
    private final InMemoryUserStore store = new InMemoryUserStore();
    private final FakePlayerGateway players = new FakePlayerGateway();
    private final RegisterUserUseCase registerUser = new RegisterUserUseCase(store, players);

    @Test
    void registeredUserIsStored() {
        User pat = userNamed("PatElCartero");
        registerUser.execute(pat, "Beginner");
        assertEquals(Optional.of(pat), store.load("PatElCartero"));
    }

    @Test
    void registeredUserGetsAPlayerWithTheChosenSkillLevel() {
        registerUser.execute(userNamed("PatElCartero"), "Beginner");
        assertEquals(List.of("PatElCartero Beginner"), players.created());
    }

    @Test
    void cannotRegisterATakenNickname() {
        registerUser.execute(userNamed("PatElCartero"), "Beginner");
        assertThrows(UserAlreadyExistsException.class, () -> registerUser.execute(userNamed("PatElCartero"), "Beginner"));
    }

    @Test
    void cannotRegisterATakenNicknameWithDifferentCase() {
        registerUser.execute(userNamed("PatElCartero"), "Beginner");
        assertThrows(UserAlreadyExistsException.class, () -> registerUser.execute(userNamed("patelcartero"), "Beginner"));
    }

    @Test
    void takenNicknameCreatesNoSecondPlayer() {
        registerUser.execute(userNamed("PatElCartero"), "Beginner");
        assertThrows(UserAlreadyExistsException.class, () -> registerUser.execute(userNamed("PatElCartero"), "Advanced"));
        assertEquals(List.of("PatElCartero Beginner"), players.created());
    }

    @Test
    void userIsNotStoredWhenThePlayerCannotBeCreated() {
        RegisterUserUseCase failing = new RegisterUserUseCase(store, (nickname, skillLevel) -> {
            throw new UncheckedIOException("Player service unavailable", new IOException());
        });
        assertThrows(UncheckedIOException.class, () -> failing.execute(userNamed("PatElCartero"), "Beginner"));
        assertEquals(Optional.empty(), store.load("PatElCartero"));
    }

    private static User userNamed(String nickname) {
        return new User(nickname, "Pat", LocalDate.of(1990, 3, 8), Gender.Male, Optional.empty());
    }
}
