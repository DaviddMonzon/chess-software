package software.ulpgc.chess.userservice.infrastructure;

import io.javalin.Javalin;
import io.javalin.http.Context;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import software.ulpgc.chess.userservice.architecture.ports.PlayerGateway;
import software.ulpgc.chess.userservice.infrastructure.adapters.gateways.HttpAuthenticationGateway;
import software.ulpgc.chess.userservice.infrastructure.adapters.persistence.InMemoryUserStore;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class MainTest {
    private static final String[] TOKEN = {"Authorization", "Bearer valid"};
    private static final String JUDIT = "{\"name\":\"Judit\",\"birthDate\":\"1976-07-23\",\"gender\":\"Female\",\"skillLevel\":\"Beginner\"}";
    private final Javalin authenticationService = Javalin.create(config -> config.routes.get("/v1/sessions/current", MainTest::answerSession)).start(0);
    private final Javalin service = userServiceWith((nickname, skillLevel) -> {});

    private static void answerSession(Context context) {
        if ("Bearer valid".equals(context.header("Authorization"))) context.result("{\"nickname\":\"Judit_P\"}");
        else context.status(401).result("{\"error\":\"Invalid or expired session\"}");
    }

    @AfterEach
    void stopServices() {
        service.stop();
        authenticationService.stop();
    }

    @Test
    void userIsRegistered() throws Exception {
        assertEquals(201, send(service, "POST", "/v1/users", JUDIT, TOKEN).statusCode());
    }

    @Test
    void currentUserSeesTheFullProfile() throws Exception {
        send(service, "POST", "/v1/users", JUDIT, TOKEN);
        HttpResponse<String> response = send(service, "GET", "/v1/users/current", "", TOKEN);
        assertEquals(200, response.statusCode());
        assertTrue(response.body().contains("\"birthDate\":\"1976-07-23\""));
    }

    @Test
    void publicProfileHidesBirthDateAndGender() throws Exception {
        send(service, "POST", "/v1/users", JUDIT, TOKEN);
        HttpResponse<String> response = send(service, "GET", "/v1/users/Judit_P", "");
        assertEquals(200, response.statusCode());
        assertFalse(response.body().contains("birthDate"));
        assertFalse(response.body().contains("gender"));
    }

    @Test
    void profileIsUpdated() throws Exception {
        send(service, "POST", "/v1/users", JUDIT, TOKEN);
        HttpResponse<String> response = send(service, "PUT", "/v1/users/current", JUDIT.replace("Judit", "Judit Polgar"), TOKEN);
        assertEquals(200, response.statusCode());
        assertTrue(response.body().contains("\"name\":\"Judit Polgar\""));
    }

    @Test
    void deletedUserIsNoLongerFound() throws Exception {
        send(service, "POST", "/v1/users", JUDIT, TOKEN);
        assertEquals(204, send(service, "DELETE", "/v1/users/current", "", TOKEN).statusCode());
        assertError(404, send(service, "GET", "/v1/users/Judit_P", ""));
    }

    @Test
    void invalidGenderIsABadRequest() throws Exception {
        assertError(400, send(service, "POST", "/v1/users", JUDIT.replace("Female", "Other"), TOKEN));
    }

    @Test
    void brokenJsonIsABadRequest() throws Exception {
        assertError(400, send(service, "POST", "/v1/users", "{", TOKEN));
    }

    @Test
    void missingTokenIsUnauthorized() throws Exception {
        assertError(401, send(service, "GET", "/v1/users/current", ""));
    }

    @Test
    void invalidTokenIsUnauthorized() throws Exception {
        assertError(401, send(service, "POST", "/v1/users", JUDIT, "Authorization", "Bearer expired"));
    }

    @Test
    void unknownUserIsNotFound() throws Exception {
        assertError(404, send(service, "GET", "/v1/users/Nobody", ""));
    }

    @Test
    void unknownRouteIsNotFound() throws Exception {
        assertError(404, send(service, "GET", "/v1/unknown", ""));
    }

    @Test
    void repeatedRegistrationIsAConflict() throws Exception {
        send(service, "POST", "/v1/users", JUDIT, TOKEN);
        assertError(409, send(service, "POST", "/v1/users", JUDIT, TOKEN));
    }

    @Test
    void unavailablePlayerServiceIsReported() throws Exception {
        Javalin withoutPlayers = userServiceWith((nickname, skillLevel) -> {
            throw new UncheckedIOException("Player service unavailable", new IOException());
        });
        try {
            assertError(503, send(withoutPlayers, "POST", "/v1/users", JUDIT, TOKEN));
        } finally {
            withoutPlayers.stop();
        }
    }

    private Javalin userServiceWith(PlayerGateway players) {
        HttpAuthenticationGateway authentication = new HttpAuthenticationGateway("http://localhost:" + authenticationService.port());
        return Javalin.create(config -> Main.init(config, new InMemoryUserStore(), players, authentication)).start(0);
    }

    private void assertError(int status, HttpResponse<String> response) {
        assertEquals(status, response.statusCode());
        assertTrue(response.body().startsWith("{\"error\":"));
    }

    private HttpResponse<String> send(Javalin target, String method, String path, String body, String... headers) throws Exception {
        HttpRequest.Builder request = HttpRequest.newBuilder(URI.create("http://localhost:" + target.port() + path)).method(method, HttpRequest.BodyPublishers.ofString(body));
        if (headers.length > 0) request.headers(headers);
        return HttpClient.newHttpClient().send(request.build(), HttpResponse.BodyHandlers.ofString());
    }
}
