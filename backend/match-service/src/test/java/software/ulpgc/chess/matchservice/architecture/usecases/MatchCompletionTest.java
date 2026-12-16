package software.ulpgc.chess.matchservice.architecture.usecases;

import org.junit.jupiter.api.Test;
import software.ulpgc.chess.matchservice.architecture.model.Color;
import software.ulpgc.chess.matchservice.architecture.model.GameOverview;
import software.ulpgc.chess.matchservice.architecture.model.GameResult;
import software.ulpgc.chess.matchservice.architecture.model.Match;
import software.ulpgc.chess.matchservice.infrastructure.adapters.persistence.InMemoryMatchStore;

import java.io.UncheckedIOException;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

public class MatchCompletionTest {
    private final InMemoryMatchStore store = new InMemoryMatchStore();
    private final FakePlayerGateway players = new FakePlayerGateway();
    private final MatchCompletion completion = new MatchCompletion(store, players);
    private final Match match = Match.of("m1", "g1", "alice", LocalDate.now()).joinedBy("bob");

    @Test
    void finishedGameStoresTheResultAndRecordsIt() {
        completion.completeIfOver(match, new GameOverview(Color.Black, 4, Optional.of(GameResult.WhiteWins)));
        assertEquals(Optional.of(GameResult.WhiteWins), store.load("m1").orElseThrow().result());
        assertEquals(List.of("m1 alice bob WhiteWins"), players.recorded());
    }

    @Test
    void ongoingGameChangesNothing() {
        assertEquals(match, completion.completeIfOver(match, new GameOverview(Color.White, 2, Optional.empty())));
        assertEquals(Optional.empty(), store.load("m1"));
        assertEquals(List.of(), players.recorded());
    }

    @Test
    void finishedMatchIsNotRecordedTwice() {
        Match finished = completion.completeIfOver(match, new GameOverview(Color.Black, 4, Optional.of(GameResult.WhiteWins)));
        completion.completeIfOver(finished, new GameOverview(Color.Black, 4, Optional.of(GameResult.WhiteWins)));
        assertEquals(1, players.recorded().size());
    }

    @Test
    void abortedMatchIsStoredButNotRecorded() {
        completion.complete(match, GameResult.Aborted);
        assertEquals(Optional.of(GameResult.Aborted), store.load("m1").orElseThrow().result());
        assertEquals(List.of(), players.recorded());
    }

    @Test
    void matchIsNotStoredAsFinishedWhenTheResultCannotBeRecorded() {
        players.setAvailable(false);
        assertThrows(UncheckedIOException.class, () -> completion.complete(match, GameResult.Draw));
        assertEquals(Optional.empty(), store.load("m1"));
    }
}
