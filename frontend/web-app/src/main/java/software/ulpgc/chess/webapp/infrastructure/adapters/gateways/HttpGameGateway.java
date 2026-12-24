package software.ulpgc.chess.webapp.infrastructure.adapters.gateways;

import com.google.gson.reflect.TypeToken;
import software.ulpgc.chess.webapp.architecture.model.Game;
import software.ulpgc.chess.webapp.architecture.ports.GameGateway;
import software.ulpgc.chess.webapp.architecture.ports.Refusal;
import software.ulpgc.chess.webapp.architecture.ports.RefusedException;

import java.lang.reflect.Type;
import java.net.URLEncoder;
import java.util.List;
import java.util.Map;

import static java.nio.charset.StandardCharsets.UTF_8;

public class HttpGameGateway implements GameGateway {
    private static final Type POSITIONS = new TypeToken<List<PositionJson>>() {}.getType();
    private final ServiceClient client;

    public HttpGameGateway(ServiceClient client) {
        this.client = client;
    }

    @Override
    public Game byId(String id) {
        return client.<GameJson>read(bodyOf(pathOf(id)), GameJson.class).toGame();
    }

    @Override
    public List<Map<String, String>> positionsOf(String id) {
        return client.<List<PositionJson>>read(bodyOf(pathOf(id) + "/positions"), POSITIONS).stream().map(PositionJson::board).toList();
    }

    private String bodyOf(String path) {
        return client.find(path).orElseThrow(() -> new RefusedException(Refusal.NOT_FOUND, "Game not found"));
    }

    private static String pathOf(String id) {
        return "/v1/games/" + URLEncoder.encode(id, UTF_8);
    }

    private record PositionJson(Map<String, String> board, String turn) {
    }
}
