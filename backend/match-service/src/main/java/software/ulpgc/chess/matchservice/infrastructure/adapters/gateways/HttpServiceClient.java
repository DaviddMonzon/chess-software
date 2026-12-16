package software.ulpgc.chess.matchservice.infrastructure.adapters.gateways;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;

public class HttpServiceClient {
    private static final Duration TIMEOUT = Duration.ofSeconds(5);
    private final String name;
    private final String url;
    private final HttpClient client;

    public HttpServiceClient(String name, String url) {
        this.name = name;
        this.url = url;
        this.client = HttpClient.newHttpClient();
    }

    public HttpRequest.Builder request(String path) {
        return HttpRequest.newBuilder(URI.create(url + path)).timeout(TIMEOUT);
    }

    public HttpResponse<String> send(HttpRequest request) {
        try {
            return client.send(request, HttpResponse.BodyHandlers.ofString());
        } catch (IOException e) {
            throw unavailable(e);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw unavailable(new IOException(e));
        }
    }

    public UncheckedIOException unavailable(int status) {
        return unavailable(new IOException(name + " service answered " + status));
    }

    private UncheckedIOException unavailable(IOException cause) {
        return new UncheckedIOException(name + " service unavailable", cause);
    }
}
