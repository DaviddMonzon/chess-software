package software.ulpgc.chess.webapp.architecture.usecases;

import org.junit.jupiter.api.Test;
import software.ulpgc.chess.webapp.architecture.model.Gender;
import software.ulpgc.chess.webapp.architecture.model.Profile;
import software.ulpgc.chess.webapp.architecture.ports.Refusal;
import software.ulpgc.chess.webapp.architecture.ports.RefusedException;

import java.time.LocalDate;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class JoinMatchUseCaseTest {
    private final FakeBackend backend = new FakeBackend();
    private final JoinMatchUseCase useCase = new JoinMatchUseCase(backend.matches());

    JoinMatchUseCaseTest() {
        backend.register("ana", new Profile("ana", "Ana", LocalDate.of(2001, 5, 2), Gender.Female, Optional.empty()), 1200);
        backend.register("luis", new Profile("luis", "Luis", LocalDate.of(2000, 1, 1), Gender.Male, Optional.empty()), 1300);
    }

    @Test
    void joinedPlayerTakesBlack() {
        String id = backend.matches().create("token-ana");
        useCase.execute("token-luis", id);
        assertEquals(Optional.of("luis"), backend.matches().byId(id).orElseThrow().black());
    }

    @Test
    void fullRoomIsRefused() {
        String id = backend.matches().create("token-ana");
        useCase.execute("token-luis", id);
        assertEquals(Refusal.MatchFull, assertThrows(RefusedException.class, () -> useCase.execute("token-luis", id)).refusal());
    }
}
