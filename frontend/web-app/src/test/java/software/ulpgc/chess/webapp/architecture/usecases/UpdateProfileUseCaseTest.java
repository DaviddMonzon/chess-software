package software.ulpgc.chess.webapp.architecture.usecases;

import org.junit.jupiter.api.Test;
import software.ulpgc.chess.webapp.architecture.model.Gender;
import software.ulpgc.chess.webapp.architecture.model.Profile;

import java.time.LocalDate;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;

class UpdateProfileUseCaseTest {
    private final FakeBackend backend = new FakeBackend();
    private final UpdateProfileUseCase useCase = new UpdateProfileUseCase(backend.users());

    UpdateProfileUseCaseTest() {
        backend.register("ana", new Profile("ana", "Ana", LocalDate.of(2001, 5, 2), Gender.Female, Optional.empty()), 1200);
    }

    @Test
    void storesTheNewProfile() {
        Profile edited = new Profile("ana", "Ana María", LocalDate.of(2001, 5, 2), Gender.Female, Optional.empty());
        useCase.execute("token-ana", edited);
        assertEquals(edited, backend.profiles.get("ana"));
    }
}
