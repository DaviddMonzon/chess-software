package software.ulpgc.chess.webapp.infrastructure;

import io.javalin.Javalin;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import software.ulpgc.chess.webapp.architecture.model.Gender;
import software.ulpgc.chess.webapp.architecture.model.Profile;
import software.ulpgc.chess.webapp.architecture.usecases.FakeBackend;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class MainTest {
    private static final Clock CLOCK = Clock.fixed(Instant.parse("2026-12-22T18:33:00Z"), ZoneId.of("Atlantic/Canary"));
    private static final String PASSWORD = "una-clave-bastante-larga";
    private final FakeBackend backend = new FakeBackend();
    private final Javalin app = Javalin.create(config -> Main.init(config, new Gateways(backend.authentication(), backend.users(), backend.players(), backend.matches(), backend.games(), pgn -> "https://lichess.org/" + pgn.length()), CLOCK)).start(0);
    private final HttpClient client = HttpClient.newHttpClient();

    MainTest() {
        backend.register("david_ms", new Profile("david_ms", "David", LocalDate.of(2003, 3, 14), Gender.Male, Optional.empty()), 1512);
        backend.register("ana", new Profile("ana", "Ana", LocalDate.of(2001, 5, 2), Gender.Female, Optional.empty()), 1487);
    }

    @AfterEach
    void stopApp() {
        app.stop();
    }

    private HttpRequest.Builder to(String path, String nickname) {
        return HttpRequest.newBuilder(URI.create("http://localhost:" + app.port() + path)).header("Cookie", "session=token-" + nickname);
    }

    private HttpResponse<String> get(String path, String nickname) throws Exception {
        return client.send(to(path, nickname).build(), HttpResponse.BodyHandlers.ofString());
    }

    private HttpResponse<String> post(String path, String nickname, String form) throws Exception {
        HttpRequest request = to(path, nickname).header("Content-Type", "application/x-www-form-urlencoded").POST(HttpRequest.BodyPublishers.ofString(form)).build();
        return client.send(request, HttpResponse.BodyHandlers.ofString());
    }

    private static void assertShows(int status, String text, HttpResponse<String> response) {
        assertEquals(status, response.statusCode(), response.body());
        assertTrue(response.body().contains(text), response.body());
    }

    @Test
    void visitorWithoutSessionIsSentToTheLogin() throws Exception {
        HttpResponse<String> response = get("/rooms", "nobody");
        assertEquals(303, response.statusCode());
        assertEquals("/login", response.headers().firstValue("Location").orElseThrow());
    }

    @Test
    void loginStartsASessionAndGoesToTheRooms() throws Exception {
        HttpResponse<String> response = post("/login", "nobody", "login=david_ms&password=" + PASSWORD);
        assertEquals("/rooms", response.headers().firstValue("Location").orElseThrow());
        assertTrue(response.headers().firstValue("Set-Cookie").orElseThrow().contains("HttpOnly"));
    }

    @Test
    void wrongPasswordKeepsTheNickname() throws Exception {
        HttpResponse<String> response = post("/login", "nobody", "login=david_ms&password=mala");
        assertShows(400, "no son correctos", response);
        assertShows(400, "value=\"david_ms\"", response);
    }

    @Test
    void signUpShowsEveryMistakeAtOnce() throws Exception {
        HttpResponse<String> response = post("/signup", "nobody", "nickname=nuevo&email=n%40correo.es&newPassword=corta&repeatPassword=corta");
        assertShows(400, "Tiene que tener entre 15 y 64 caracteres.", response);
        assertShows(400, "Elige tu nivel.", response);
    }

    @Test
    void roomsShowTheWaitingMatchesOfOthers() throws Exception {
        backend.matches().create("token-ana");
        HttpResponse<String> response = get("/rooms", "david_ms");
        assertShows(200, "A10C3E", response);
        assertShows(200, "1487", response);
        assertShows(200, "Unirse", response);
    }

    @Test
    void creatingARoomOpensItsMatch() throws Exception {
        HttpResponse<String> response = post("/rooms", "david_ms", "");
        assertEquals("/matches/a10c3e0", response.headers().firstValue("Location").orElseThrow());
        assertShows(200, "Juegas con blancas", get("/matches/a10c3e0", "david_ms"));
    }

    @Test
    void stateOfTheMatchIsJson() throws Exception {
        backend.matches().join("token-ana", backend.matches().create("token-david_ms"));
        HttpResponse<String> response = get("/matches/a10c3e0/state", "david_ms");
        assertEquals("application/json", response.headers().firstValue("Content-Type").orElseThrow());
        assertShows(200, "\"legalMoves\":[{\"from\":\"e2\",\"to\":\"e4\"}]", response);
    }

    @Test
    void lichessImportAnswersTheUrlOfTheGame() throws Exception {
        backend.matches().join("token-ana", backend.matches().create("token-david_ms"));
        assertShows(200, "{\"url\":\"https://lichess.org/", post("/matches/a10c3e0/lichess", "david_ms", ""));
    }

    @Test
    void illegalMoveIsExplainedInSpanish() throws Exception {
        backend.matches().join("token-ana", backend.matches().create("token-david_ms"));
        HttpRequest request = to("/matches/a10c3e0/moves", "david_ms").POST(HttpRequest.BodyPublishers.ofString("{\"from\":\"e2\",\"to\":\"e5\"}")).build();
        assertShows(400, "Esa jugada no es legal.", client.send(request, HttpResponse.BodyHandlers.ofString()));
    }

    @Test
    void profileShowsYourDataAndRivalsDoNot() throws Exception {
        assertShows(200, "Tus datos", get("/profile", "david_ms"));
        HttpResponse<String> rival = get("/players/ana", "david_ms");
        assertShows(200, "Ana", rival);
        assertTrue(!rival.body().contains("Tus datos"));
    }

    @Test
    void newPasswordMustDifferFromTheCurrentOne() throws Exception {
        assertShows(400, "Tiene que ser distinta de la actual.", post("/profile/password", "david_ms", "password=" + PASSWORD + "&newPassword=" + PASSWORD + "&repeatPassword=" + PASSWORD));
    }

    @Test
    void closingTheAccountEndsTheSession() throws Exception {
        HttpResponse<String> response = post("/profile/closure", "ana", "password=" + PASSWORD);
        assertEquals("/login", response.headers().firstValue("Location").orElseThrow());
        assertTrue(backend.players.containsKey("ana"));
    }

    @Test
    void unknownPageIsShownInSpanish() throws Exception {
        assertShows(404, "No está aquí", get("/matches/unknown", "david_ms"));
    }

    @Test
    void incompleteMoveIsABadRequest() throws Exception {
        backend.matches().join("token-ana", backend.matches().create("token-david_ms"));
        HttpRequest request = to("/matches/a10c3e0/moves", "david_ms").POST(HttpRequest.BodyPublishers.ofString("{")).build();
        assertShows(400, "Falta la casilla", client.send(request, HttpResponse.BodyHandlers.ofString()));
    }

    @Test
    void joiningARoomOpensTheMatch() throws Exception {
        String id = backend.matches().create("token-ana");
        assertEquals("/matches/" + id, post("/matches/" + id + "/join", "david_ms", "").headers().firstValue("Location").orElseThrow());
    }

    @Test
    void joiningAFullRoomIsExplained() throws Exception {
        String id = backend.matches().create("token-ana");
        post("/matches/" + id + "/join", "david_ms", "");
        assertShows(409, "Alguien se ha unido antes que tú.", post("/matches/" + id + "/join", "david_ms", ""));
    }

    @Test
    void resigningAnswersNoContent() throws Exception {
        backend.matches().join("token-ana", backend.matches().create("token-david_ms"));
        assertEquals(204, post("/matches/a10c3e0/resignation", "david_ms", "").statusCode());
        assertTrue(backend.matches().byId("a10c3e0").orElseThrow().isFinished());
    }

    @Test
    void positionsOfAMatchAreJson() throws Exception {
        backend.matches().join("token-ana", backend.matches().create("token-david_ms"));
        assertShows(200, "WhitePawn", get("/matches/a10c3e0/positions", "david_ms"));
    }

    @Test
    void scoresheetCanBeDownloaded() throws Exception {
        backend.matches().join("token-ana", backend.matches().create("token-david_ms"));
        HttpResponse<String> response = get("/matches/a10c3e0/scoresheet?download", "david_ms");
        assertShows(200, "1. e4", response);
        assertTrue(response.headers().firstValue("Content-Disposition").orElseThrow().contains("partida-A10C3E.pgn"));
    }

    @Test
    void rankingIsShown() throws Exception {
        assertShows(200, "Ranking", get("/ranking", "david_ms"));
    }

    @Test
    void loggingOutEndsTheSession() throws Exception {
        assertEquals("/login", post("/logout", "david_ms", "").headers().firstValue("Location").orElseThrow());
        assertEquals(Optional.empty(), backend.authentication().nicknameOf("token-david_ms"));
    }

    @Test
    void editedProfileIsStored() throws Exception {
        assertEquals("/profile", post("/profile/edit", "david_ms", "name=David+M&birthDate=2003-03-14&gender=Male&photoUrl=").headers().firstValue("Location").orElseThrow());
        assertEquals("David M", backend.profiles.get("david_ms").name());
    }

    @Test
    void emailChangeAsksForThePassword() throws Exception {
        assertShows(400, "contraseña", post("/profile/email", "david_ms", "email=david%40example.com&password=otra"));
    }
}
