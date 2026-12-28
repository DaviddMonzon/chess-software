package software.ulpgc.chess.webapp.architecture.usecases;

import org.junit.jupiter.api.Test;
import software.ulpgc.chess.webapp.architecture.model.Gender;
import software.ulpgc.chess.webapp.architecture.model.PlayerProfile;
import software.ulpgc.chess.webapp.architecture.model.Profile;

import java.time.LocalDate;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;

class RetrievePlayerProfileUseCaseTest {
    private final FakeBackend backend = new FakeBackend();
    private final RetrievePlayerProfileUseCase useCase = new RetrievePlayerProfileUseCase(backend.users(), backend.players(), backend.matches());

    RetrievePlayerProfileUseCaseTest() {
        backend.register("ana", new Profile("ana", "Ana", LocalDate.of(2001, 5, 2), Gender.Female, Optional.empty()), 1200);
    }

    @Test
    void joinsPlayerProfileAndHistory() {
        backend.matches().create("token-ana");
        PlayerProfile profile = useCase.execute("ana").orElseThrow();
        assertEquals(1200, profile.player().rating());
        assertEquals("Ana", profile.profile().orElseThrow().name());
        assertEquals(1, profile.history().size());
    }

    @Test
    void unknownPlayerHasNoProfile() {
        assertEquals(Optional.empty(), useCase.execute("nadie"));
    }
}
