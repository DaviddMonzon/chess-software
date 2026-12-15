package software.ulpgc.chess.playerservice.infrastructure.adapters.endpoints;

import io.javalin.Javalin;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;

import static org.junit.jupiter.api.Assertions.assertEquals;

public class InternalEndPointTest {
    private final Javalin service = Javalin.create(config -> {
        config.routes.post("/internal", new InternalEndPoint("secret", context -> context.result("done")));
        config.routes.exception(InvalidServiceKeyException.class, (exception, context) -> context.status(401));
    }).start(0);

    @AfterEach
    void stopService() {
        service.stop();
    }

    @Test
    void requestWithTheKeyReachesTheEndPoint() throws IOException, InterruptedException {
        assertEquals(200, statusWith(request().header(InternalEndPoint.HEADER, "secret")));
    }

    @Test
    void requestWithAWrongKeyIsRejected() throws IOException, InterruptedException {
        assertEquals(401, statusWith(request().header(InternalEndPoint.HEADER, "guess")));
    }

    @Test
    void requestWithoutKeyIsRejected() throws IOException, InterruptedException {
        assertEquals(401, statusWith(request()));
    }

    private HttpRequest.Builder request() {
        return HttpRequest.newBuilder(URI.create("http://localhost:" + service.port() + "/internal")).POST(HttpRequest.BodyPublishers.noBody());
    }

    private static int statusWith(HttpRequest.Builder request) throws IOException, InterruptedException {
        return HttpClient.newHttpClient().send(request.build(), HttpResponse.BodyHandlers.discarding()).statusCode();
    }
}
