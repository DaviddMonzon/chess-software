package software.ulpgc.chess.userservice.infrastructure.adapters.gateways;

import com.google.gson.Gson;
import com.google.gson.JsonObject;
import software.ulpgc.chess.userservice.architecture.ports.PlayerGateway;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.Map;

public class HttpPlayerGateway implements PlayerGateway {
    private static final Duration TIMEOUT = Duration.ofSeconds(5);
    private static final int CONFLICT = 409;
    private final String url;
    private final HttpClient client;

    public HttpPlayerGateway(String url) {
        this.url = url;
        this.client = HttpClient.newHttpClient();
    }

    @Override
    public void create(String nickname, String skillLevel) {
        send(HttpRequest.newBuilder(URI.create(url + "/v1/players"))
                .timeout(TIMEOUT)
                .POST(HttpRequest.BodyPublishers.ofString(new Gson().toJson(Map.of("nickname", nickname, "skillLevel", skillLevel))))
                .build());
    }

    private void send(HttpRequest request) {
        try {
            check(client.send(request, HttpResponse.BodyHandlers.ofString()));
        } catch (IOException e) {
            throw unavailable(e);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw unavailable(new IOException(e));
        }
    }

    private void check(HttpResponse<String> response) {
        if (response.statusCode() == 400) throw new IllegalArgumentException(errorOf(response.body()));
        if (response.statusCode() >= 300 && response.statusCode() != CONFLICT) throw unavailable(new IOException("Player service answered " + response.statusCode()));
    }

    private static String errorOf(String json) {
        return new Gson().fromJson(json, JsonObject.class).get("error").getAsString();
    }

    private static UncheckedIOException unavailable(IOException cause) {
        return new UncheckedIOException("Player service unavailable", cause);
    }
}
