package software.ulpgc.chess.matchservice.infrastructure.adapters.gateways;

import com.google.gson.Gson;
import software.ulpgc.chess.matchservice.architecture.model.GameResult;
import software.ulpgc.chess.matchservice.architecture.ports.PlayerGateway;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.Map;

public class HttpPlayerGateway implements PlayerGateway {
    private static final Duration TIMEOUT = Duration.ofSeconds(5);
    private static final int NOT_FOUND = 404;
    private static final int CONFLICT = 409;
    private static final String SERVICE_KEY_HEADER = "Service-Key";
    private final String url;
    private final String serviceKey;
    private final HttpClient client;

    public HttpPlayerGateway(String url, String serviceKey) {
        this.url = url;
        this.serviceKey = serviceKey;
        this.client = HttpClient.newHttpClient();
    }

    @Override
    public boolean exists(String nickname) {
        String path = "/v1/players/" + URLEncoder.encode(nickname, StandardCharsets.UTF_8);
        return send(HttpRequest.newBuilder(URI.create(url + path)).timeout(TIMEOUT).header(SERVICE_KEY_HEADER, serviceKey).GET().build(), NOT_FOUND) != NOT_FOUND;
    }

    @Override
    public void record(String matchId, String white, String black, GameResult result) {
        String body = new Gson().toJson(Map.of("matchId", matchId, "white", white, "black", black, "result", result.name()));
        send(HttpRequest.newBuilder(URI.create(url + "/v1/results")).timeout(TIMEOUT).header(SERVICE_KEY_HEADER, serviceKey).POST(HttpRequest.BodyPublishers.ofString(body)).build(), CONFLICT);
    }

    private int send(HttpRequest request, int acceptedError) {
        try {
            return checked(client.send(request, HttpResponse.BodyHandlers.ofString()).statusCode(), acceptedError);
        } catch (IOException e) {
            throw unavailable(e);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw unavailable(new IOException(e));
        }
    }

    private static int checked(int status, int acceptedError) {
        if (status >= 300 && status != acceptedError) throw unavailable(new IOException("Player service answered " + status));
        return status;
    }

    private static UncheckedIOException unavailable(IOException cause) {
        return new UncheckedIOException("Player service unavailable", cause);
    }
}
