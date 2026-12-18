package software.ulpgc.chess.matchservice.infrastructure.adapters.gateways;

import io.javalin.Javalin;
import io.javalin.http.Context;
import io.javalin.http.UnauthorizedResponse;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import software.ulpgc.chess.matchservice.architecture.model.Color;
import software.ulpgc.chess.matchservice.architecture.model.GameOverview;
import software.ulpgc.chess.matchservice.architecture.model.GameResult;
import software.ulpgc.chess.matchservice.architecture.model.Match;
import software.ulpgc.chess.matchservice.architecture.model.Move;
import software.ulpgc.chess.matchservice.architecture.usecases.GameOverException;

import java.io.UncheckedIOException;
import java.time.Instant;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

public class HttpGameGatewayTest {
    private final Javalin gameService = Javalin.create(config -> {
        config.routes.before(context -> {
            if (!"secret".equals(context.header("Service-Key"))) throw new UnauthorizedResponse();
        });
        config.routes.post("/v1/games", context -> context.status(201).result("{\"id\":\"g1\"}"));
        config.routes.get("/v1/games/g1", context -> context.result("{\"moves\":[{\"from\":\"e2\",\"to\":\"e4\"}],\"turn\":\"Black\",\"status\":\"Ongoing\",\"result\":\"Unfinished\"}"));
        config.routes.get("/v1/games/mate", context -> context.result("{\"moves\":[{\"from\":\"f2\",\"to\":\"f3\"}],\"turn\":\"White\",\"status\":\"Checkmate\",\"result\":\"BlackWins\"}"));
        config.routes.post("/v1/games/g1/moves", HttpGameGatewayTest::answerMove);
        config.routes.post("/v1/games/g1/resignation", HttpGameGatewayTest::answerResignation);
        config.routes.get("/v1/games/g1/scoresheet", context -> context.result(context.queryString()));
        config.routes.post("/v1/games/over/moves", context -> context.status(409).result("{\"error\":\"Game is over\"}"));
    }).start(0);
    private final HttpGameGateway gateway = new HttpGameGateway("http://localhost:" + gameService.port(), "secret");

    private static void answerMove(Context context) {
        if (context.body().contains("\"to\":\"e4\"")) context.result("{\"status\":\"Ongoing\"}");
        else context.status(400).result("{\"error\":\"Illegal move\"}");
    }

    private static void answerResignation(Context context) {
        if (context.body().contains("\"color\":\"Black\"")) context.result("{\"status\":\"BlackResigned\"}");
        else context.status(400).result("{\"error\":\"Missing color\"}");
    }

    @AfterEach
    void stopGameService() {
        gameService.stop();
    }

    @Test
    void createReturnsTheGameId() {
        assertEquals("g1", gateway.create());
    }

    @Test
    void overviewIsReadFromTheGame() {
        assertEquals(new GameOverview(Color.Black, 1, Optional.empty()), gateway.overview("g1"));
    }

    @Test
    void resultOfAFinishedGameIsRead() {
        assertEquals(Optional.of(GameResult.BlackWins), gateway.overview("mate").result());
    }

    @Test
    void legalMoveReturnsTheStatus() {
        assertEquals("Ongoing", gateway.move("g1", new Move("e2", "e4", Optional.empty())));
    }

    @Test
    void illegalMoveIsRejectedWithItsReason() {
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
                () -> gateway.move("g1", new Move("e2", "e5", Optional.empty())));
        assertEquals("Illegal move", exception.getMessage());
    }

    @Test
    void resignationIsSentWithThePlayerColor() {
        assertDoesNotThrow(() -> gateway.resign("g1", Color.Black));
    }

    @Test
    void scoresheetIsAskedWithThePlayersAndTheDateOfTheMatch() {
        Match match = Match.of("m1", "g1", "alice", Instant.parse("2026-12-15T10:00:00Z")).joinedBy("bob smith");
        assertEquals("white=alice&black=bob+smith&date=2026-12-15", gateway.scoresheet(match));
    }

    @Test
    void scoresheetOfAMatchWithoutOpponentHasNoBlackPlayer() {
        assertEquals("white=alice&date=2026-12-15", gateway.scoresheet(Match.of("m1", "g1", "alice", Instant.parse("2026-12-15T10:00:00Z"))));
    }

    @Test
    void finishedGameIsReportedAsOver() {
        assertThrows(GameOverException.class, () -> gateway.move("over", new Move("e2", "e4", Optional.empty())));
    }

    @Test
    void unexpectedAnswerIsReportedAsUnavailable() {
        assertThrows(UncheckedIOException.class, () -> gateway.overview("unknown"));
    }

    @Test
    void wrongServiceKeyIsReportedAsUnavailable() {
        assertThrows(UncheckedIOException.class, () -> new HttpGameGateway("http://localhost:" + gameService.port(), "guess").create());
    }

    @Test
    void unavailableGameServiceIsReported() {
        assertThrows(UncheckedIOException.class, () -> new HttpGameGateway("http://localhost:1", "secret").create());
    }
}
