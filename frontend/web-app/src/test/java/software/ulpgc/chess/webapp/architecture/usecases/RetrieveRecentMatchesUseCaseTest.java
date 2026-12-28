package software.ulpgc.chess.webapp.architecture.usecases;

import org.junit.jupiter.api.Test;
import software.ulpgc.chess.webapp.architecture.model.Gender;
import software.ulpgc.chess.webapp.architecture.model.Match;
import software.ulpgc.chess.webapp.architecture.model.Profile;

import java.time.LocalDate;
import java.util.Optional;
import java.util.stream.IntStream;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class RetrieveRecentMatchesUseCaseTest {
    private final FakeBackend backend = new FakeBackend();
    private final RetrieveRecentMatchesUseCase useCase = new RetrieveRecentMatchesUseCase(backend.matches());

    RetrieveRecentMatchesUseCaseTest() {
        backend.register("ana", new Profile("ana", "Ana", LocalDate.of(2001, 5, 2), Gender.Female, Optional.empty()), 1200);
    }

    @Test
    void keepsOnlyTheFiveLatestFinishedMatches() {
        IntStream.range(0, 7).forEach(_ -> new ResignMatchUseCase(backend.matches()).execute("token-ana", backend.matches().create("token-ana")));
        backend.matches().create("token-ana");
        assertEquals(5, useCase.execute("ana").size());
        assertTrue(useCase.execute("ana").stream().allMatch(Match::isFinished));
    }
}
