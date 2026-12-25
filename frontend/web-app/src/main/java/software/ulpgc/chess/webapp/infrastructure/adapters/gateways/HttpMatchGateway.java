package software.ulpgc.chess.webapp.infrastructure.adapters.gateways;

import com.google.gson.reflect.TypeToken;
import software.ulpgc.chess.webapp.architecture.model.Match;
import software.ulpgc.chess.webapp.architecture.model.Move;
import software.ulpgc.chess.webapp.architecture.ports.MatchGateway;

import java.lang.reflect.Type;
import java.net.URLEncoder;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import static java.nio.charset.StandardCharsets.UTF_8;

public class HttpMatchGateway implements MatchGateway {
    private static final Type MATCHES = new TypeToken<List<MatchJson>>() {}.getType();
    private final ServiceClient client;

    public HttpMatchGateway(ServiceClient client) {
        this.client = client;
    }

    @Override
    public String create(String token) {
        return client.<Map<String, String>>read(client.post("/v1/matches", Map.of(), token), Map.class).get("id");
    }

    @Override
    public List<Match> waiting() {
        return matchesOf(client.find("/v1/matches/waiting").orElse("[]"));
    }

    @Override
    public Optional<Match> byId(String id) {
        return client.find(pathOf(id)).map(body -> client.<MatchJson>read(body, MatchJson.class).toMatch());
    }

    @Override
    public void join(String token, String id) {
        client.post(pathOf(id) + "/join", Map.of(), token);
    }

    @Override
    public void move(String token, String id, Move move) {
        client.post(pathOf(id) + "/moves", MoveJson.of(move), token);
    }

    @Override
    public void resign(String token, String id) {
        client.post(pathOf(id) + "/resignation", Map.of(), token);
    }

    @Override
    public List<Match> historyOf(String nickname) {
        return matchesOf(client.find("/v1/matches?player=" + URLEncoder.encode(nickname, UTF_8)).orElse("[]"));
    }

    @Override
    public String scoresheetOf(String id) {
        return client.find(pathOf(id) + "/scoresheet").orElse("");
    }

    private List<Match> matchesOf(String body) {
        return client.<List<MatchJson>>read(body, MATCHES).stream().map(MatchJson::toMatch).toList();
    }

    private static String pathOf(String id) {
        return "/v1/matches/" + URLEncoder.encode(id, UTF_8);
    }
}
