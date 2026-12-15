package software.ulpgc.chess.userservice.infrastructure.adapters.gateways;

import io.javalin.Javalin;
import io.javalin.http.Context;
import io.javalin.http.UnauthorizedResponse;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;

import java.io.UncheckedIOException;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

public class HttpPlayerGatewayTest {
    private final Javalin playerService = Javalin.create(config -> {
        config.routes.before(context -> {
            if (!"secret".equals(context.header("Service-Key"))) throw new UnauthorizedResponse();
        });
        config.routes.post("/v1/players", HttpPlayerGatewayTest::answerCreation);
    }).start(0);
    private final HttpPlayerGateway gateway = new HttpPlayerGateway("http://localhost:" + playerService.port(), "secret");

    private static void answerCreation(Context context) {
        if (context.body().contains("\"skillLevel\":\"Expert\"")) context.status(400).result("{\"error\":\"Invalid skillLevel: Expert\"}");
        else if (context.body().contains("\"nickname\":\"Magnus\"")) context.status(409).result("{\"error\":\"Player already exists: Magnus\"}");
        else if (context.body().contains("\"nickname\":\"Broken\"")) context.status(500);
        else context.status(201).result("{}");
    }

    @AfterEach
    void stopPlayerService() {
        playerService.stop();
    }

    @Test
    void newPlayerIsCreated() {
        assertDoesNotThrow(() -> gateway.create("Hikaru", "Beginner"));
    }

    @Test
    void existingPlayerIsAccepted() {
        assertDoesNotThrow(() -> gateway.create("Magnus", "Beginner"));
    }

    @Test
    void invalidSkillLevelIsRejectedWithItsReason() {
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () -> gateway.create("Hikaru", "Expert"));
        assertEquals("Invalid skillLevel: Expert", exception.getMessage());
    }

    @Test
    void unexpectedAnswerIsReportedAsUnavailable() {
        assertThrows(UncheckedIOException.class, () -> gateway.create("Broken", "Beginner"));
    }

    @Test
    void wrongServiceKeyIsReportedAsUnavailable() {
        assertThrows(UncheckedIOException.class, () -> new HttpPlayerGateway("http://localhost:" + playerService.port(), "guess").create("Hikaru", "Beginner"));
    }

    @Test
    void unavailablePlayerServiceIsReported() {
        assertThrows(UncheckedIOException.class, () -> new HttpPlayerGateway("http://localhost:1", "secret").create("Hikaru", "Beginner"));
    }
}
