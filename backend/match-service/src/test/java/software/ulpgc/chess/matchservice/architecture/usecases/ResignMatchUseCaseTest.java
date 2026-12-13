package software.ulpgc.chess.matchservice.architecture.usecases;

import org.junit.jupiter.api.Test;
import software.ulpgc.chess.matchservice.architecture.model.Color;
import software.ulpgc.chess.matchservice.architecture.model.GameResult;
import software.ulpgc.chess.matchservice.architecture.model.Match;
import software.ulpgc.chess.matchservice.infrastructure.adapters.persistence.InMemoryMatchStore;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

public class ResignMatchUseCaseTest {
    private final InMemoryMatchStore store = new InMemoryMatchStore();
    private final FakeGameGateway gateway = new FakeGameGateway(Color.White);
    private final String id = new CreateMatchUseCase(store, gateway).execute("alice");
    private final ResignMatchUseCase resignMatch = new ResignMatchUseCase(store, gateway);

    @Test
    void resignationIsForwardedWithThePlayerColor() {
        new JoinMatchUseCase(store).execute(id, "bob");
        assertEquals("BlackResigned", resignMatch.execute(id, "bob"));
        assertEquals(Color.Black, gateway.resignedColor());
    }

    @Test
    void opponentWinsTheMatch() {
        new JoinMatchUseCase(store).execute(id, "bob");
        resignMatch.execute(id, "alice");
        assertEquals(Optional.of(GameResult.BlackWins), store.load(id).orElseThrow().result());
    }

    @Test
    void outsiderCannotResign() {
        new JoinMatchUseCase(store).execute(id, "bob");
        assertThrows(NotAPlayerException.class, () -> resignMatch.execute(id, "carol"));
    }

    @Test
    void cannotResignWhileAwaitingOpponent() {
        assertThrows(AwaitingOpponentException.class, () -> resignMatch.execute(id, "alice"));
    }

    @Test
    void cannotResignAFinishedMatch() {
        new JoinMatchUseCase(store).execute(id, "bob");
        resignMatch.execute(id, "alice");
        assertThrows(GameOverException.class, () -> resignMatch.execute(id, "bob"));
    }

    @Test
    void unknownMatchIsNotFound() {
        assertThrows(MatchNotFoundException.class, () -> resignMatch.execute("unknown", "alice"));
    }
}
