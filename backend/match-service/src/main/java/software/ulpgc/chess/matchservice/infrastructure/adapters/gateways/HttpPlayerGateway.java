package software.ulpgc.chess.matchservice.infrastructure.adapters.gateways;

import com.google.gson.Gson;
import software.ulpgc.chess.matchservice.architecture.model.GameResult;
import software.ulpgc.chess.matchservice.architecture.ports.PlayerGateway;

import java.net.URLEncoder;
import java.net.http.HttpRequest;
import java.nio.charset.StandardCharsets;
import java.util.Map;

public class HttpPlayerGateway implements PlayerGateway {
    private static final int NOT_FOUND = 404;
    private static final int CONFLICT = 409;
    private static final String SERVICE_KEY_HEADER = "Service-Key";
    private final HttpServiceClient client;
    private final String serviceKey;

    public HttpPlayerGateway(String url, String serviceKey) {
        this.client = new HttpServiceClient("Player", url);
        this.serviceKey = serviceKey;
    }

    @Override
    public boolean exists(String nickname) {
        String path = "/v1/players/" + URLEncoder.encode(nickname, StandardCharsets.UTF_8);
        return send(client.request(path).header(SERVICE_KEY_HEADER, serviceKey).GET().build(), NOT_FOUND) != NOT_FOUND;
    }

    @Override
    public void record(String matchId, String white, String black, GameResult result) {
        String body = new Gson().toJson(Map.of("matchId", matchId, "white", white, "black", black, "result", result.name()));
        send(client.request("/v1/results").header(SERVICE_KEY_HEADER, serviceKey).POST(HttpRequest.BodyPublishers.ofString(body)).build(), CONFLICT);
    }

    private int send(HttpRequest request, int acceptedError) {
        return checked(client.send(request).statusCode(), acceptedError);
    }

    private int checked(int status, int acceptedError) {
        if (status >= 300 && status != acceptedError) throw client.unavailable(status);
        return status;
    }
}
