package software.ulpgc.chess.matchservice.infrastructure;

import com.google.gson.Gson;
import com.google.gson.JsonObject;
import io.javalin.Javalin;
import io.javalin.http.Context;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import software.ulpgc.chess.matchservice.architecture.model.Color;
import software.ulpgc.chess.matchservice.architecture.ports.GameGateway;
import software.ulpgc.chess.matchservice.architecture.usecases.FakeGameGateway;
import software.ulpgc.chess.matchservice.architecture.usecases.FakePlayerGateway;
import software.ulpgc.chess.matchservice.infrastructure.adapters.gateways.HttpAuthenticationGateway;
import software.ulpgc.chess.matchservice.infrastructure.adapters.persistence.InMemoryMatchStore;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class MainTest {
    private static final String E2E4 = "{\"from\":\"e2\",\"to\":\"e4\"}";
    private final Javalin authenticationService = Javalin.create(config -> config.routes.get("/v1/sessions/current", MainTest::answerSession)).start(0);
    private final FakePlayerGateway players = new FakePlayerGateway();
    private Javalin service = matchServiceWith(new FakeGameGateway(Color.White));

    private static void answerSession(Context context) {
        String nickname = String.valueOf(context.header("Authorization")).replace("Bearer ", "");
        if (Set.of("alice", "bob", "carol").contains(nickname)) context.result("{\"nickname\":\"" + nickname + "\"}");
        else context.status(401).result("{\"error\":\"Invalid or expired session\"}");
    }

    @AfterEach
    void stopServices() {
        service.stop();
        authenticationService.stop();
    }

    @Test
    void createdMatchIsWaitingForAnOpponent() throws Exception {
        HttpResponse<String> created = send("POST", "/v1/matches", "", "alice");
        assertEquals(201, created.statusCode());
        assertTrue(send("GET", "/v1/matches/waiting", "").body().contains(field("id", created)));
    }

    @Test
    void joinedMatchHasBlack() throws Exception {
        String id = matchOfAliceAndBob();
        HttpResponse<String> response = send("GET", "/v1/matches/" + id, "");
        assertEquals(200, response.statusCode());
        assertEquals("bob", field("black", response));
    }

    @Test
    void playerWithTheTurnMoves() throws Exception {
        HttpResponse<String> response = send("POST", "/v1/matches/" + matchOfAliceAndBob() + "/moves", E2E4, "alice");
        assertEquals(200, response.statusCode());
        assertEquals("Ongoing", field("status", response));
    }

    @Test
    void resigningAWaitingMatchCancelsIt() throws Exception {
        String id = field("id", send("POST", "/v1/matches", "", "alice"));
        assertEquals("Aborted", field("result", send("POST", "/v1/matches/" + id + "/resignation", "", "alice")));
        assertEquals("[]", send("GET", "/v1/matches/waiting", "").body());
    }

    @Test
    void historyAndScoresheetAreAvailable() throws Exception {
        String id = matchOfAliceAndBob();
        assertTrue(send("GET", "/v1/matches?player=alice", "").body().contains(id));
        assertEquals(200, send("GET", "/v1/matches/" + id + "/scoresheet", "").statusCode());
    }

    @Test
    void historyWithoutPlayerIsABadRequest() throws Exception {
        assertError(400, send("GET", "/v1/matches", ""));
    }

    @Test
    void historyWithBlankPlayerIsABadRequest() throws Exception {
        assertError(400, send("GET", "/v1/matches?player=", ""));
        assertError(400, send("GET", "/v1/matches?player=%20%20", ""));
    }

    @Test
    void brokenJsonIsABadRequest() throws Exception {
        assertError(400, send("POST", "/v1/matches/" + matchOfAliceAndBob() + "/moves", "{", "alice"));
    }

    @Test
    void missingTokenIsUnauthorized() throws Exception {
        assertError(401, send("POST", "/v1/matches", ""));
    }

    @Test
    void outsiderCannotMove() throws Exception {
        assertError(403, send("POST", "/v1/matches/" + matchOfAliceAndBob() + "/moves", E2E4, "carol"));
    }

    @Test
    void unknownMatchIsNotFound() throws Exception {
        assertError(404, send("GET", "/v1/matches/unknown", ""));
    }

    @Test
    void unknownRouteIsNotFound() throws Exception {
        assertError(404, send("GET", "/v1/unknown", ""));
    }

    @Test
    void joiningYourOwnMatchIsAConflict() throws Exception {
        String id = field("id", send("POST", "/v1/matches", "", "alice"));
        assertError(409, send("POST", "/v1/matches/" + id + "/join", "", "alice"));
    }

    @Test
    void joiningAFullMatchIsAConflict() throws Exception {
        assertError(409, send("POST", "/v1/matches/" + matchOfAliceAndBob() + "/join", "", "carol"));
    }

    @Test
    void movingOutOfTurnIsAConflict() throws Exception {
        assertError(409, send("POST", "/v1/matches/" + matchOfAliceAndBob() + "/moves", E2E4, "bob"));
    }

    @Test
    void resultLostWhilePlayerServiceIsDownIsCompletedLater() throws Exception {
        service.stop();
        service = matchServiceWith(new FakeGameGateway(Color.White, "Checkmate"));
        String id = matchOfAliceAndBob();
        players.setAvailable(false);
        assertError(503, send("POST", "/v1/matches/" + id + "/moves", E2E4, "alice"));
        players.setAvailable(true);
        assertEquals("WhiteWins", field("result", send("GET", "/v1/matches/" + id, "")));
    }

    private String matchOfAliceAndBob() throws Exception {
        String id = field("id", send("POST", "/v1/matches", "", "alice"));
        send("POST", "/v1/matches/" + id + "/join", "", "bob");
        return id;
    }

    private Javalin matchServiceWith(GameGateway games) {
        HttpAuthenticationGateway authentication = new HttpAuthenticationGateway("http://localhost:" + authenticationService.port());
        return Javalin.create(config -> Main.init(config, new InMemoryMatchStore(), games, players, authentication)).start(0);
    }

    private static String field(String name, HttpResponse<String> response) {
        return new Gson().fromJson(response.body(), JsonObject.class).get(name).getAsString();
    }

    private void assertError(int status, HttpResponse<String> response) {
        assertEquals(status, response.statusCode());
        assertTrue(response.body().startsWith("{\"error\":"));
    }

    private HttpResponse<String> send(String method, String path, String body, String... player) throws Exception {
        HttpRequest.Builder request = HttpRequest.newBuilder(URI.create("http://localhost:" + service.port() + path)).method(method, HttpRequest.BodyPublishers.ofString(body));
        if (player.length > 0) request.header("Authorization", "Bearer " + player[0]);
        return HttpClient.newHttpClient().send(request.build(), HttpResponse.BodyHandlers.ofString());
    }
}
