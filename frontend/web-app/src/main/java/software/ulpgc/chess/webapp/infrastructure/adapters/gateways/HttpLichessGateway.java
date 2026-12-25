package software.ulpgc.chess.webapp.infrastructure.adapters.gateways;

import software.ulpgc.chess.webapp.architecture.ports.BackendException;
import software.ulpgc.chess.webapp.architecture.ports.LichessGateway;

import java.net.URLEncoder;
import java.time.Duration;

import static java.nio.charset.StandardCharsets.UTF_8;

public class HttpLichessGateway implements LichessGateway {
    private final ServiceClient client;

    public HttpLichessGateway(String url, Duration timeout) {
        this.client = new ServiceClient(url, timeout);
    }

    @Override
    public String importedUrlOf(String pgn) {
        ImportedGame game = client.read(client.postForm("/api/import", "pgn=" + URLEncoder.encode(pgn, UTF_8)), ImportedGame.class);
        if (game.url() == null) throw new BackendException("Lichess answered no url", null);
        return game.url();
    }

    private record ImportedGame(String url) {
    }
}
