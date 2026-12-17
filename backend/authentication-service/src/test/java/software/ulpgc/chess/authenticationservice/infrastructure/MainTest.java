package software.ulpgc.chess.authenticationservice.infrastructure;

import com.google.gson.Gson;
import com.google.gson.JsonObject;
import io.javalin.Javalin;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import software.ulpgc.chess.authenticationservice.infrastructure.adapters.hashing.Pbkdf2PasswordHasher;
import software.ulpgc.chess.authenticationservice.infrastructure.adapters.persistence.InMemoryAccountStore;
import software.ulpgc.chess.authenticationservice.infrastructure.adapters.persistence.InMemorySessionStore;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class MainTest {
    private static final String PASSWORD = "correct horse battery";
    private static final String MAGNUS = "{\"nickname\":\"Magnus\",\"email\":\"magnus@example.com\",\"password\":\"" + PASSWORD + "\"}";
    private static final String CREDENTIALS = "{\"login\":\"Magnus\",\"password\":\"" + PASSWORD + "\"}";
    private final Javalin service = Javalin.create(config -> Main.init(config, new InMemoryAccountStore(), new InMemorySessionStore(), new Pbkdf2PasswordHasher())).start(0);

    @AfterEach
    void stopService() {
        service.stop();
    }

    @Test
    void accountIsCreated() throws Exception {
        assertEquals(201, send("POST", "/v1/accounts", MAGNUS).statusCode());
    }

    @Test
    void loggedInSessionGivesItsNickname() throws Exception {
        HttpResponse<String> response = send("GET", "/v1/sessions/current", "", "Authorization", "Bearer " + logIn());
        assertEquals(200, response.statusCode());
        assertEquals("Magnus", field("nickname", response));
    }

    @Test
    void passwordIsChanged() throws Exception {
        String body = "{\"currentPassword\":\"" + PASSWORD + "\",\"newPassword\":\"another long password\"}";
        assertEquals(204, send("PUT", "/v1/accounts/current/password", body, "Authorization", "Bearer " + logIn()).statusCode());
    }

    @Test
    void emailIsChanged() throws Exception {
        String body = "{\"password\":\"" + PASSWORD + "\",\"email\":\"carlsen@example.com\"}";
        HttpResponse<String> response = send("PUT", "/v1/accounts/current/email", body, "Authorization", "Bearer " + logIn());
        assertEquals(200, response.statusCode());
        assertEquals("carlsen@example.com", field("email", response));
    }

    @Test
    void loggedOutSessionIsNoLongerValid() throws Exception {
        String token = logIn();
        assertEquals(204, send("DELETE", "/v1/sessions/current", "", "Authorization", "Bearer " + token).statusCode());
        assertError(401, send("GET", "/v1/sessions/current", "", "Authorization", "Bearer " + token));
    }

    @Test
    void closedAccountCannotLogIn() throws Exception {
        assertEquals(204, send("POST", "/v1/accounts/current/closure", "{\"password\":\"" + PASSWORD + "\"}", "Authorization", "Bearer " + logIn()).statusCode());
        assertError(401, send("POST", "/v1/sessions", CREDENTIALS));
    }

    @Test
    void shortPasswordIsABadRequest() throws Exception {
        assertError(400, send("POST", "/v1/accounts", "{\"nickname\":\"Magnus\",\"email\":\"magnus@example.com\",\"password\":\"short\"}"));
    }

    @Test
    void brokenJsonIsABadRequest() throws Exception {
        assertError(400, send("POST", "/v1/accounts", "{"));
    }

    @Test
    void wrongPasswordIsUnauthorized() throws Exception {
        send("POST", "/v1/accounts", MAGNUS);
        assertError(401, send("POST", "/v1/sessions", "{\"login\":\"Magnus\",\"password\":\"not the right password\"}"));
    }

    @Test
    void missingTokenIsUnauthorizedBeforeReadingTheBody() throws Exception {
        assertError(401, send("PUT", "/v1/accounts/current/password", ""));
    }

    @Test
    void invalidTokenIsUnauthorizedBeforeReadingBrokenJson() throws Exception {
        assertError(401, send("PUT", "/v1/accounts/current/password", "{", "Authorization", "Bearer nope"));
        assertError(401, send("PUT", "/v1/accounts/current/email", "{", "Authorization", "Bearer nope"));
        assertError(401, send("POST", "/v1/accounts/current/closure", "{", "Authorization", "Bearer nope"));
    }

    @Test
    void loggingOutAnInvalidOrClosedSessionIsUnauthorized() throws Exception {
        String token = logIn();
        send("DELETE", "/v1/sessions/current", "", "Authorization", "Bearer " + token);
        assertError(401, send("DELETE", "/v1/sessions/current", "", "Authorization", "Bearer " + token));
        assertError(401, send("DELETE", "/v1/sessions/current", "", "Authorization", "Bearer nope"));
    }

    @Test
    void wrongCurrentPasswordIsForbidden() throws Exception {
        String body = "{\"currentPassword\":\"not the right password\",\"newPassword\":\"another long password\"}";
        assertError(403, send("PUT", "/v1/accounts/current/password", body, "Authorization", "Bearer " + logIn()));
    }

    @Test
    void unknownRouteIsNotFound() throws Exception {
        assertError(404, send("GET", "/v1/unknown", ""));
    }

    @Test
    void repeatedAccountIsAConflict() throws Exception {
        send("POST", "/v1/accounts", MAGNUS);
        assertError(409, send("POST", "/v1/accounts", MAGNUS));
    }

    private String logIn() throws Exception {
        send("POST", "/v1/accounts", MAGNUS);
        return field("token", send("POST", "/v1/sessions", CREDENTIALS));
    }

    private static String field(String name, HttpResponse<String> response) {
        return new Gson().fromJson(response.body(), JsonObject.class).get(name).getAsString();
    }

    private void assertError(int status, HttpResponse<String> response) {
        assertEquals(status, response.statusCode());
        assertTrue(response.body().startsWith("{\"error\":"));
    }

    private HttpResponse<String> send(String method, String path, String body, String... headers) throws Exception {
        HttpRequest.Builder request = HttpRequest.newBuilder(URI.create("http://localhost:" + service.port() + path)).method(method, HttpRequest.BodyPublishers.ofString(body));
        if (headers.length > 0) request.headers(headers);
        return HttpClient.newHttpClient().send(request.build(), HttpResponse.BodyHandlers.ofString());
    }
}
