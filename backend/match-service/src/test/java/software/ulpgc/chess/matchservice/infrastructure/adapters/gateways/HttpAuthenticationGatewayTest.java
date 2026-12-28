package software.ulpgc.chess.matchservice.infrastructure.adapters.gateways;

import io.javalin.Javalin;
import io.javalin.http.Context;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import software.ulpgc.chess.matchservice.architecture.usecases.InvalidSessionException;

import java.io.UncheckedIOException;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

public class HttpAuthenticationGatewayTest {
    private final Javalin authenticationService = Javalin.create(config -> config.routes.get("/v1/sessions/current", HttpAuthenticationGatewayTest::answerSession)).start(0);
    private final HttpAuthenticationGateway gateway = new HttpAuthenticationGateway("http://localhost:" + authenticationService.port());

    private static void answerSession(Context context) {
        String authorization = context.header("Authorization");
        if ("Bearer valid".equals(authorization)) context.result("{\"nickname\":\"Magnus\"}");
        else if ("Bearer broken".equals(authorization)) context.status(500);
        else context.status(401).result("{\"error\":\"Invalid or expired session\"}");
    }

    @AfterEach
    void stopAuthenticationService() {
        authenticationService.stop();
    }

    @Test
    void validTokenGivesItsNickname() {
        assertEquals("Magnus", gateway.nicknameOf("valid"));
    }

    @Test
    void invalidTokenIsRejected() {
        assertThrows(InvalidSessionException.class, () -> gateway.nicknameOf("expired"));
    }

    @Test
    void unexpectedAnswerIsReportedAsUnavailable() {
        assertThrows(UncheckedIOException.class, () -> gateway.nicknameOf("broken"));
    }

    @Test
    void unavailableAuthenticationServiceIsReported() {
        assertThrows(UncheckedIOException.class, () -> new HttpAuthenticationGateway("http://localhost:1").nicknameOf("valid"));
    }
}
