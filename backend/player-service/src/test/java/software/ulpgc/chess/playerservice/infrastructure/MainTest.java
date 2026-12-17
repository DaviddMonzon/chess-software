package software.ulpgc.chess.playerservice.infrastructure;

import io.javalin.Javalin;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import software.ulpgc.chess.playerservice.infrastructure.adapters.persistence.InMemoryPlayerStore;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class MainTest {
    private static final String[] SERVICE_KEY = {"Service-Key", "secret"};
    private static final String MAGNUS = "{\"nickname\":\"Magnus\",\"skillLevel\":\"Beginner\"}";
    private static final String RESULT = "{\"matchId\":\"m1\",\"white\":\"Magnus\",\"black\":\"Hikaru\",\"result\":\"WhiteWins\"}";
    private final Javalin service = Javalin.create(config -> Main.init(config, new InMemoryPlayerStore(), "secret")).start(0);

    @AfterEach
    void stopService() {
        service.stop();
    }

    @Test
    void playerIsCreated() throws Exception {
        assertEquals(201, send("POST", "/v1/players", MAGNUS, SERVICE_KEY).statusCode());
    }

    @Test
    void createdPlayerIsRetrieved() throws Exception {
        send("POST", "/v1/players", MAGNUS, SERVICE_KEY);
        HttpResponse<String> response = send("GET", "/v1/players/Magnus", "");
        assertEquals(200, response.statusCode());
        assertTrue(response.body().contains("\"rating\":800"));
    }

    @Test
    void invalidSkillLevelIsABadRequest() throws Exception {
        assertError(400, send("POST", "/v1/players", "{\"nickname\":\"Magnus\",\"skillLevel\":\"Expert\"}", SERVICE_KEY));
    }

    @Test
    void brokenJsonIsABadRequest() throws Exception {
        assertError(400, send("POST", "/v1/players", "{", SERVICE_KEY));
    }

    @Test
    void wrongServiceKeyIsUnauthorized() throws Exception {
        assertError(401, send("POST", "/v1/players", MAGNUS, "Service-Key", "guess"));
    }

    @Test
    void unknownPlayerIsNotFound() throws Exception {
        assertError(404, send("GET", "/v1/players/Hikaru", ""));
    }

    @Test
    void unknownRouteIsNotFound() throws Exception {
        assertError(404, send("GET", "/v1/unknown", ""));
    }

    @Test
    void rankingListsPlayersWithGames() throws Exception {
        send("POST", "/v1/players", MAGNUS, SERVICE_KEY);
        send("POST", "/v1/players", "{\"nickname\":\"Hikaru\",\"skillLevel\":\"Beginner\"}", SERVICE_KEY);
        send("POST", "/v1/results", RESULT, SERVICE_KEY);
        HttpResponse<String> response = send("GET", "/v1/players", "");
        assertEquals(200, response.statusCode());
        assertTrue(response.body().startsWith("[{\"nickname\":\"Magnus\""));
    }

    @Test
    void repeatedPlayerIsAConflict() throws Exception {
        send("POST", "/v1/players", MAGNUS, SERVICE_KEY);
        assertError(409, send("POST", "/v1/players", MAGNUS, SERVICE_KEY));
    }

    @Test
    void resultIsRecordedOnlyOnce() throws Exception {
        send("POST", "/v1/players", MAGNUS, SERVICE_KEY);
        send("POST", "/v1/players", "{\"nickname\":\"Hikaru\",\"skillLevel\":\"Beginner\"}", SERVICE_KEY);
        assertEquals(200, send("POST", "/v1/results", RESULT, SERVICE_KEY).statusCode());
        assertError(409, send("POST", "/v1/results", RESULT, SERVICE_KEY));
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
