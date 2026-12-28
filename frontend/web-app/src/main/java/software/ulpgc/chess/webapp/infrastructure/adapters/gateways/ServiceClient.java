package software.ulpgc.chess.webapp.infrastructure.adapters.gateways;

import com.google.gson.Gson;
import software.ulpgc.chess.webapp.architecture.ports.BackendException;
import software.ulpgc.chess.webapp.architecture.ports.UnreachableBackendException;

import java.io.IOException;
import java.lang.reflect.Type;
import java.net.ConnectException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.net.http.HttpTimeoutException;
import java.time.Duration;
import java.util.Optional;
import java.util.Set;

import static java.net.http.HttpRequest.BodyPublishers.ofString;

public class ServiceClient {
    private static final Gson GSON = new Gson();
    private static final Set<Integer> UNAVAILABLE = Set.of(502, 503, 504);
    private final String url;
    private final Duration timeout;
    private final HttpClient client = HttpClient.newHttpClient();

    public ServiceClient(String url, Duration timeout) {
        this.url = url;
        this.timeout = timeout;
    }

    public Optional<String> find(String path) {
        HttpResponse<String> response = send(request(path).GET());
        return response.statusCode() == 404 ? Optional.empty() : Optional.of(bodyOf(response));
    }

    public String get(String path, String token) {
        return bodyOf(send(authorized(path, token).GET()));
    }

    public String post(String path, Object body) {
        return bodyOf(send(request(path).POST(ofString(GSON.toJson(body)))));
    }

    public String post(String path, Object body, String token) {
        return bodyOf(send(authorized(path, token).POST(ofString(GSON.toJson(body)))));
    }

    public String postForm(String path, String form) {
        return bodyOf(send(request(path).setHeader("Content-Type", "application/x-www-form-urlencoded").POST(ofString(form))));
    }

    public String put(String path, Object body, String token) {
        return bodyOf(send(authorized(path, token).PUT(ofString(GSON.toJson(body)))));
    }

    public void delete(String path, String token) {
        bodyOf(send(authorized(path, token).DELETE()));
    }

    public <T> T read(String body, Type type) {
        try {
            return Optional.<T>ofNullable(GSON.fromJson(body, type)).orElseThrow();
        } catch (RuntimeException e) {
            throw new BackendException(url + " answered invalid data", e);
        }
    }

    private HttpRequest.Builder request(String path) {
        return HttpRequest.newBuilder(URI.create(url + path)).timeout(timeout).setHeader("Content-Type", "application/json").setHeader("Accept", "application/json");
    }

    private HttpRequest.Builder authorized(String path, String token) {
        return request(path).header("Authorization", "Bearer " + token);
    }

    private String bodyOf(HttpResponse<String> response) {
        if (response.statusCode() / 100 == 2) return response.body();
        if (response.statusCode() / 100 == 4) throw Refusals.of(response.statusCode(), read(response.body(), ErrorJson.class));
        if (UNAVAILABLE.contains(response.statusCode())) throw new UnreachableBackendException(url + " answered " + response.statusCode(), null);
        throw new BackendException(url + " answered " + response.statusCode() + ": " + response.body(), null);
    }

    private HttpResponse<String> send(HttpRequest.Builder request) {
        try {
            return client.send(request.build(), HttpResponse.BodyHandlers.ofString());
        } catch (ConnectException | HttpTimeoutException e) {
            throw new UnreachableBackendException(url + " is unreachable", e);
        } catch (IOException e) {
            throw new BackendException(url + " did not answer", e);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new BackendException(url + " was interrupted", e);
        }
    }
}
