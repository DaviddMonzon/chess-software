package software.ulpgc.chess.webapp.architecture.usecases;

import org.junit.jupiter.api.Test;
import software.ulpgc.chess.webapp.architecture.model.Gender;
import software.ulpgc.chess.webapp.architecture.model.Profile;
import software.ulpgc.chess.webapp.architecture.model.Room;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;

class RetrieveRoomsUseCaseTest {
    private final FakeBackend backend = new FakeBackend();
    private final RetrieveRoomsUseCase useCase = new RetrieveRoomsUseCase(backend.matches(), backend.players());

    @Test
    void eachWaitingRoomCarriesTheRatingOfItsCreator() {
        backend.register("ana", new Profile("ana", "Ana", LocalDate.of(2001, 5, 2), Gender.Female, Optional.empty()), 1487);
        String id = backend.matches().create("token-ana");
        assertEquals(List.of(new Room(backend.matches().byId(id).orElseThrow(), 1487)), useCase.execute());
    }

    @Test
    void joinedRoomsAreLeftOut() {
        backend.register("ana", new Profile("ana", "Ana", LocalDate.of(2001, 5, 2), Gender.Female, Optional.empty()), 1487);
        backend.register("luis", new Profile("luis", "Luis", LocalDate.of(2000, 1, 1), Gender.Male, Optional.empty()), 1300);
        backend.matches().join("token-luis", backend.matches().create("token-ana"));
        assertEquals(List.of(), useCase.execute());
    }
}
