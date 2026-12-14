package software.ulpgc.chess.matchservice.infrastructure.adapters.gateways;

import com.google.gson.Gson;
import com.google.gson.JsonObject;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;

public class HttpAuthenticationGateway {
    private static final Duration TIMEOUT = Duration.ofSeconds(5);
    private final String url;
    private final HttpClient client;

    public HttpAuthenticationGateway(String url) {
        this.url = url;
        this.client = HttpClient.newHttpClient();
    }

    public String nicknameOf(String token) {
        return new Gson().fromJson(send(sessionRequest(token)), JsonObject.class).get("nickname").getAsString();
    }

    private HttpRequest sessionRequest(String token) {
        return HttpRequest.newBuilder(URI.create(url + "/v1/sessions/current"))
                .timeout(TIMEOUT)
                .header("Authorization", "Bearer " + token)
                .GET()
                .build();
    }

    private String send(HttpRequest request) {
        try {
            return checked(client.send(request, HttpResponse.BodyHandlers.ofString()));
        } catch (IOException e) {
            throw unavailable(e);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw unavailable(new IOException(e));
        }
    }

    private String checked(HttpResponse<String> response) {
        if (response.statusCode() == 401) throw new InvalidSessionException();
        if (response.statusCode() >= 300) throw unavailable(new IOException("Authentication service answered " + response.statusCode()));
        return response.body();
    }

    private static UncheckedIOException unavailable(IOException cause) {
        return new UncheckedIOException("Authentication service unavailable", cause);
    }
}
