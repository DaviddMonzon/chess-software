package software.ulpgc.chess.webapp.infrastructure.adapters.gateways;

import io.javalin.Javalin;
import io.javalin.http.Context;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import software.ulpgc.chess.webapp.architecture.ports.BackendException;

import java.time.Duration;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class HttpLichessGatewayTest {
    private final Javalin lichess = Javalin.create(config -> config.routes.post("/api/import", this::importGame)).start(0);
    private final HttpLichessGateway gateway = new HttpLichessGateway("http://localhost:" + lichess.port(), Duration.ofSeconds(5));

    private void importGame(Context context) {
        if (!"application/json".equals(context.header("Accept"))) context.status(303).header("Location", "/R6iLjwz5");
        else context.result(context.formParam("pgn").startsWith("[Event") ? "{\"id\":\"R6iLjwz5\",\"url\":\"https://lichess.org/R6iLjwz5\"}" : "{}");
    }

    @AfterEach
    void stopLichess() {
        lichess.stop();
    }

    @Test
    void sendsThePgnAsAFormAndAnswersTheUrl() {
        assertEquals("https://lichess.org/R6iLjwz5", gateway.importedUrlOf("[Event \"Casual\"]\n\n1. e4 e5 *"));
    }

    @Test
    void answerWithoutUrlIsABackendFailure() {
        assertThrows(BackendException.class, () -> gateway.importedUrlOf("1. e4"));
    }
}
