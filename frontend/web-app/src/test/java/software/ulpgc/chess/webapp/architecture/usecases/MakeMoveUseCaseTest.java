package software.ulpgc.chess.webapp.architecture.usecases;

import org.junit.jupiter.api.Test;
import software.ulpgc.chess.webapp.architecture.model.Gender;
import software.ulpgc.chess.webapp.architecture.model.Move;
import software.ulpgc.chess.webapp.architecture.model.Profile;
import software.ulpgc.chess.webapp.architecture.ports.Refusal;
import software.ulpgc.chess.webapp.architecture.ports.RefusedException;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class MakeMoveUseCaseTest {
    private final FakeBackend backend = new FakeBackend();
    private final MakeMoveUseCase useCase = new MakeMoveUseCase(backend.matches());

    MakeMoveUseCaseTest() {
        backend.register("ana", new Profile("ana", "Ana", LocalDate.of(2001, 5, 2), Gender.Female, Optional.empty()), 1200);
    }

    @Test
    void sendsTheMove() {
        useCase.execute("token-ana", backend.matches().create("token-ana"), new Move("e2", "e4", Optional.empty()));
        assertEquals(List.of("move e2e4"), backend.calls);
    }

    @Test
    void illegalMoveIsRefused() {
        String id = backend.matches().create("token-ana");
        assertEquals(Refusal.IllegalMove, assertThrows(RefusedException.class, () -> useCase.execute("token-ana", id, new Move("e2", "e5", Optional.empty()))).refusal());
    }
}
