package software.ulpgc.chess.matchservice.infrastructure.adapters.gateways;

import io.javalin.Javalin;
import io.javalin.http.Context;
import io.javalin.http.UnauthorizedResponse;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import software.ulpgc.chess.matchservice.architecture.model.GameResult;

import java.io.UncheckedIOException;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class HttpPlayerGatewayTest {
    private final Javalin playerService = Javalin.create(config -> {
        config.routes.before(context -> {
            if (!"secret".equals(context.header("Service-Key"))) throw new UnauthorizedResponse();
        });
        config.routes.get("/v1/players/Magnus", context -> context.result("{\"nickname\":\"Magnus\"}"));
        config.routes.get("/v1/players/Broken", context -> context.status(500));
        config.routes.get("/v1/players/{nickname}", context -> context.status(404).result("{\"error\":\"Player not found\"}"));
        config.routes.post("/v1/results", HttpPlayerGatewayTest::answerResult);
    }).start(0);
    private final HttpPlayerGateway gateway = new HttpPlayerGateway("http://localhost:" + playerService.port(), "secret");

    private static void answerResult(Context context) {
        if (context.body().contains("\"matchId\":\"repeated\"")) context.status(409).result("{\"error\":\"Result already recorded\"}");
        else if (context.body().contains("\"matchId\":\"broken\"")) context.status(500);
        else if (context.body().contains("\"result\":\"WhiteWins\"")) context.result("{}");
        else context.status(400).result("{\"error\":\"Unexpected body\"}");
    }

    @AfterEach
    void stopPlayerService() {
        playerService.stop();
    }

    @Test
    void registeredPlayerExists() {
        assertTrue(gateway.exists("Magnus"));
    }

    @Test
    void unknownPlayerDoesNotExist() {
        assertFalse(gateway.exists("Hikaru"));
    }

    @Test
    void unexpectedAnswerToExistsIsReportedAsUnavailable() {
        assertThrows(UncheckedIOException.class, () -> gateway.exists("Broken"));
    }

    @Test
    void resultIsRecorded() {
        assertDoesNotThrow(() -> gateway.record("m1", "Magnus", "Hikaru", GameResult.WhiteWins));
    }

    @Test
    void alreadyRecordedResultIsAccepted() {
        assertDoesNotThrow(() -> gateway.record("repeated", "Magnus", "Hikaru", GameResult.WhiteWins));
    }

    @Test
    void unexpectedAnswerToRecordIsReportedAsUnavailable() {
        assertThrows(UncheckedIOException.class, () -> gateway.record("broken", "Magnus", "Hikaru", GameResult.WhiteWins));
    }

    @Test
    void wrongServiceKeyIsReportedAsUnavailable() {
        assertThrows(UncheckedIOException.class, () -> new HttpPlayerGateway("http://localhost:" + playerService.port(), "guess").record("m1", "Magnus", "Hikaru", GameResult.WhiteWins));
    }

    @Test
    void unavailablePlayerServiceIsReported() {
        assertThrows(UncheckedIOException.class, () -> new HttpPlayerGateway("http://localhost:1", "secret").exists("Magnus"));
    }
}
