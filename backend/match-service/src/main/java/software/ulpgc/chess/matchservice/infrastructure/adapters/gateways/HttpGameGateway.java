package software.ulpgc.chess.matchservice.infrastructure.adapters.gateways;

import com.google.gson.Gson;
import com.google.gson.JsonObject;
import software.ulpgc.chess.matchservice.architecture.model.Color;
import software.ulpgc.chess.matchservice.architecture.model.GameOverview;
import software.ulpgc.chess.matchservice.architecture.model.GameResult;
import software.ulpgc.chess.matchservice.architecture.model.Match;
import software.ulpgc.chess.matchservice.architecture.model.Move;
import software.ulpgc.chess.matchservice.architecture.ports.GameGateway;
import software.ulpgc.chess.matchservice.architecture.usecases.GameOverException;

import java.net.URLEncoder;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;
import java.util.stream.Stream;

public class HttpGameGateway implements GameGateway {
    private static final String SERVICE_KEY_HEADER = "Service-Key";
    private final HttpServiceClient client;
    private final String serviceKey;

    public HttpGameGateway(String url, String serviceKey) {
        this.client = new HttpServiceClient("Game", url);
        this.serviceKey = serviceKey;
    }

    @Override
    public String create() {
        return field("id", send(post("/v1/games", "")));
    }

    @Override
    public GameOverview overview(String gameId) {
        JsonObject game = new Gson().fromJson(send(get("/v1/games/" + gameId)), JsonObject.class);
        return new GameOverview(Color.valueOf(game.get("turn").getAsString()), game.getAsJsonArray("moves").size(), resultOf(game.get("result").getAsString()));
    }

    private static Optional<GameResult> resultOf(String result) {
        return Optional.of(result).filter(value -> !value.equals("Unfinished")).map(GameResult::valueOf);
    }

    @Override
    public String move(String gameId, Move move) {
        return field("status", send(post("/v1/games/" + gameId + "/moves", bodyOf(move))));
    }

    @Override
    public String resign(String gameId, Color color) {
        return field("status", send(post("/v1/games/" + gameId + "/resignation", new Gson().toJson(Map.of("color", color.name())))));
    }

    @Override
    public String scoresheet(Match match) {
        return send(get("/v1/games/" + match.gameId() + "/scoresheet?" + tagsOf(match)));
    }

    private static String tagsOf(Match match) {
        return Stream.of(Optional.of("white=" + encoded(match.white())), match.black().map(black -> "black=" + encoded(black)), Optional.of("date=" + LocalDate.ofInstant(match.createdAt(), ZoneOffset.UTC)))
                .flatMap(Optional::stream)
                .collect(Collectors.joining("&"));
    }

    private static String encoded(String value) {
        return URLEncoder.encode(value, StandardCharsets.UTF_8);
    }

    private HttpRequest get(String path) {
        return client.request(path).header(SERVICE_KEY_HEADER, serviceKey).GET().build();
    }

    private HttpRequest post(String path, String body) {
        return client.request(path).header(SERVICE_KEY_HEADER, serviceKey).POST(HttpRequest.BodyPublishers.ofString(body)).build();
    }

    private String bodyOf(Move move) {
        return new Gson().toJson(new MoveBody(move.from(), move.to(), move.promotion().orElse(null)));
    }

    private String send(HttpRequest request) {
        return checked(client.send(request));
    }

    private String checked(HttpResponse<String> response) {
        if (response.statusCode() == 400) throw new IllegalArgumentException(field("error", response.body()));
        if (response.statusCode() == 409) throw new GameOverException();
        if (response.statusCode() >= 300) throw client.unavailable(response.statusCode());
        return response.body();
    }

    private String field(String name, String json) {
        return new Gson().fromJson(json, JsonObject.class).get(name).getAsString();
    }

    private record MoveBody(String from, String to, String promotion) {
    }
}
