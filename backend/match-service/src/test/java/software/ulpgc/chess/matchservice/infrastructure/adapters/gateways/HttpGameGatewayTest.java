package software.ulpgc.chess.matchservice.infrastructure.adapters.gateways;

import io.javalin.Javalin;
import io.javalin.http.Context;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import software.ulpgc.chess.matchservice.architecture.model.Color;
import software.ulpgc.chess.matchservice.architecture.model.Move;

import java.io.UncheckedIOException;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

public class HttpGameGatewayTest {
    private final Javalin gameService = Javalin.create(config -> {
        config.routes.post("/games", context -> context.status(201).result("{\"id\":\"g1\"}"));
        config.routes.get("/games/g1", context -> context.result("{\"turn\":\"Black\"}"));
        config.routes.post("/games/g1/moves", HttpGameGatewayTest::answerMove);
    }).start(0);
    private final HttpGameGateway gateway = new HttpGameGateway("http://localhost:" + gameService.port());

    private static void answerMove(Context context) {
        if (context.body().contains("\"to\":\"e4\"")) context.result("{\"status\":\"Ongoing\"}");
        else context.status(400).result("{\"error\":\"Illegal move\"}");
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
    void turnIsReadFromTheGame() {
        assertEquals(Color.Black, gateway.turn("g1"));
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
    void unexpectedAnswerIsReportedAsUnavailable() {
        assertThrows(UncheckedIOException.class, () -> gateway.turn("unknown"));
    }

    @Test
    void unavailableGameServiceIsReported() {
        assertThrows(UncheckedIOException.class, () -> new HttpGameGateway("http://localhost:1").create());
    }
}
