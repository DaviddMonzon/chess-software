package software.ulpgc.chess.webapp.infrastructure.adapters.gateways;

import com.google.gson.reflect.TypeToken;
import software.ulpgc.chess.webapp.architecture.model.Player;
import software.ulpgc.chess.webapp.architecture.ports.PlayerGateway;

import java.net.URLEncoder;
import java.util.List;
import java.util.Optional;

import static java.nio.charset.StandardCharsets.UTF_8;

public class HttpPlayerGateway implements PlayerGateway {
    private final ServiceClient client;

    public HttpPlayerGateway(ServiceClient client) {
        this.client = client;
    }

    @Override
    public List<Player> ranking() {
        return client.read(client.find("/v1/players").orElse("[]"), new TypeToken<List<Player>>() {}.getType());
    }

    @Override
    public Optional<Player> byNickname(String nickname) {
        return client.find("/v1/players/" + URLEncoder.encode(nickname, UTF_8)).map(body -> client.read(body, Player.class));
    }
}
