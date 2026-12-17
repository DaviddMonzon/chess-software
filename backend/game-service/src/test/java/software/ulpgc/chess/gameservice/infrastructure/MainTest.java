package software.ulpgc.chess.gameservice.infrastructure;

import com.google.gson.Gson;
import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import io.javalin.Javalin;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import software.ulpgc.chess.gameservice.infrastructure.adapters.persistence.InMemoryGameStore;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class MainTest {
    private static final String[] SERVICE_KEY = {"Service-Key", "secret"};
    private final Javalin service = Javalin.create(config -> Main.init(config, new InMemoryGameStore(), "secret")).start(0);

    @AfterEach
    void stopService() {
        service.stop();
    }

    @Test
    void gameIsCreated() throws Exception {
        assertEquals(201, send("POST", "/v1/games", "", SERVICE_KEY).statusCode());
    }

    @Test
    void newGameIsUnfinishedWithWhiteToMove() throws Exception {
        HttpResponse<String> response = send("GET", "/v1/games/" + newGame(), "");
        assertEquals(200, response.statusCode());
        assertEquals("White", field("turn", response));
        assertEquals("Unfinished", field("result", response));
    }

    @Test
    void legalMoveIsMade() throws Exception {
        HttpResponse<String> response = move(newGame(), "e2", "e4");
        assertEquals(200, response.statusCode());
        assertEquals("Ongoing", field("status", response));
    }

    @Test
    void checkmateGivesTheResult() throws Exception {
        String id = newGame();
        move(id, "f2", "f3");
        move(id, "e7", "e5");
        move(id, "g2", "g4");
        assertEquals("Checkmate", field("status", move(id, "d8", "h4")));
        assertEquals("BlackWins", field("result", send("GET", "/v1/games/" + id, "")));
    }

    @Test
    void positionsAreListedFromTheInitialOne() throws Exception {
        String id = newGame();
        move(id, "e2", "e4");
        HttpResponse<String> response = send("GET", "/v1/games/" + id + "/positions", "");
        assertEquals(200, response.statusCode());
        assertEquals(2, new Gson().fromJson(response.body(), JsonArray.class).size());
    }

    @Test
    void resignationEndsTheGame() throws Exception {
        String id = newGame();
        assertEquals("WhiteResigned", field("status", send("POST", "/v1/games/" + id + "/resignation", "{\"color\":\"White\"}", SERVICE_KEY)));
        assertError(409, move(id, "e2", "e4"));
    }

    @Test
    void scoresheetIsAPgn() throws Exception {
        String id = newGame();
        move(id, "e2", "e4");
        HttpResponse<String> response = send("GET", "/v1/games/" + id + "/scoresheet?white=alice&black=bob&date=2026-12-16", "", SERVICE_KEY);
        assertEquals(200, response.statusCode());
        assertTrue(response.body().contains("[White \"alice\"]"));
        assertTrue(response.body().contains("1. e4"));
    }

    @Test
    void illegalMoveIsABadRequest() throws Exception {
        assertError(400, move(newGame(), "e2", "e5"));
    }

    @Test
    void brokenJsonIsABadRequest() throws Exception {
        assertError(400, send("POST", "/v1/games/" + newGame() + "/moves", "{", SERVICE_KEY));
    }

    @Test
    void invalidDateIsABadRequest() throws Exception {
        assertError(400, send("GET", "/v1/games/" + newGame() + "/scoresheet?date=yesterday", "", SERVICE_KEY));
    }

    @Test
    void wrongServiceKeyIsUnauthorized() throws Exception {
        assertError(401, send("POST", "/v1/games", "", "Service-Key", "guess"));
    }

    @Test
    void unknownGameIsNotFound() throws Exception {
        assertError(404, send("GET", "/v1/games/unknown", ""));
    }

    @Test
    void unknownRouteIsNotFound() throws Exception {
        assertError(404, send("GET", "/v1/unknown", ""));
    }

    private String newGame() throws Exception {
        return field("id", send("POST", "/v1/games", "", SERVICE_KEY));
    }

    private HttpResponse<String> move(String id, String from, String to) throws Exception {
        return send("POST", "/v1/games/" + id + "/moves", "{\"from\":\"" + from + "\",\"to\":\"" + to + "\"}", SERVICE_KEY);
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
