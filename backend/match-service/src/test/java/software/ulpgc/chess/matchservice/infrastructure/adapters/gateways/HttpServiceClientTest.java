package software.ulpgc.chess.matchservice.infrastructure.adapters.gateways;

import io.javalin.Javalin;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;

import java.io.UncheckedIOException;
import java.net.URI;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

public class HttpServiceClientTest {
    private final Javalin service = Javalin.create(config -> config.routes.get("/v1/pieces", context -> context.status(418).result("Teapot"))).start(0);
    private final HttpServiceClient client = new HttpServiceClient("Board", "http://localhost:" + service.port());

    @AfterEach
    void stopService() {
        service.stop();
    }

    @Test
    void requestIsAddressedToThePathOfTheService() {
        assertEquals(URI.create("http://localhost:" + service.port() + "/v1/pieces"), client.request("/v1/pieces").build().uri());
    }

    @Test
    void anyAnswerIsReturnedAsItIs() {
        assertEquals(418, client.send(client.request("/v1/pieces").GET().build()).statusCode());
    }

    @Test
    void unreachableServiceIsReportedAsUnavailable() {
        HttpServiceClient unreachable = new HttpServiceClient("Board", "http://localhost:1");
        UncheckedIOException exception = assertThrows(UncheckedIOException.class, () -> unreachable.send(unreachable.request("/v1/pieces").GET().build()));
        assertEquals("Board service unavailable", exception.getMessage());
    }

    @Test
    void unexpectedAnswerNamesTheServiceAndTheStatus() {
        UncheckedIOException exception = client.unavailable(500);
        assertEquals("Board service unavailable", exception.getMessage());
        assertEquals("Board service answered 500", exception.getCause().getMessage());
    }
}
