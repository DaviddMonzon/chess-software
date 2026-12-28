package software.ulpgc.chess.webapp.architecture.usecases;

import org.junit.jupiter.api.Test;
import software.ulpgc.chess.webapp.architecture.model.Gender;
import software.ulpgc.chess.webapp.architecture.model.Profile;
import software.ulpgc.chess.webapp.architecture.model.PublicProfile;

import java.time.LocalDate;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;

class RetrievePublicProfileUseCaseTest {
    private final FakeBackend backend = new FakeBackend();
    private final RetrievePublicProfileUseCase useCase = new RetrievePublicProfileUseCase(backend.users());

    RetrievePublicProfileUseCaseTest() {
        backend.register("ana", new Profile("ana", "Ana", LocalDate.of(2001, 5, 2), Gender.Female, Optional.empty()), 1200);
    }

    @Test
    void returnsTheNameOfAnotherPlayer() {
        assertEquals(Optional.of(new PublicProfile("ana", "Ana", Optional.empty())), useCase.execute("ana"));
    }

    @Test
    void unknownNicknameHasNoProfile() {
        assertEquals(Optional.empty(), useCase.execute("nadie"));
    }
}
